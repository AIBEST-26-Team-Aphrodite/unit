use proc_macro::TokenStream;
use syn::{
    ItemFn, Result, Type,
    parse::{Parse, ParseStream},
    parse_macro_input,
};

struct MacroArgs {
    ctx_type: Type,
}

impl Parse for MacroArgs {
    fn parse(input: ParseStream) -> Result<Self> {
        let target_type: Type = input.parse()?;
        Ok(MacroArgs {
            ctx_type: target_type,
        })
    }
}

#[proc_macro_attribute]
pub fn exn_error(attr: TokenStream, item: TokenStream) -> TokenStream {
    let args = parse_macro_input!(attr as MacroArgs);
    let mut input_fn = parse_macro_input!(item as ItemFn);

    let ctx_type = &args.ctx_type;

    let original_return_type = match &input_fn.sig.output {
        syn::ReturnType::Type(_, ty) => quote::quote! { #ty },
        syn::ReturnType::Default => quote::quote! { () },
    };

    let original_block = input_fn.block;
    let mut existing_ident = None;

    for input in input_fn.sig.inputs.iter() {
        if let syn::FnArg::Typed(pat_type) = input {
            // BONUS BUG FIX HERE (See note below)
            let ty = &pat_type.ty;
            let type_string = quote::quote!(#ty).to_string();

            if type_string.contains(&quote::quote!(#ctx_type).to_string())
                && let syn::Pat::Ident(pat_ident) = &*pat_type.pat
            {
                existing_ident = Some(pat_ident.ident.clone());
                break;
            }
        }
    }

    let logging_ctx_ident = match existing_ident {
        Some(ident) => ident,
        None => {
            let fallback_ident = syn::Ident::new("__logging_ctx", proc_macro2::Span::call_site());
            let log_arg: syn::FnArg = syn::parse_quote! {
                axum::Extension(#fallback_ident): axum::Extension<#ctx_type>
            };
            input_fn.sig.inputs.insert(0, log_arg);
            fallback_ident
        }
    };

    input_fn.sig.output = syn::parse_quote! {
        -> impl axum::response::IntoResponse
    };

    input_fn.block = syn::parse_quote! {
        {
            let res: #original_return_type = async move #original_block .await;

            match res {
                ::std::result::Result::Ok(val) => ::axum::response::IntoResponse::into_response(val),
                ::std::result::Result::Err(exn_err) => {
                    use std::ops::Deref;

                    let http_err: &HttpError = exn_err.deref();

                    if let HttpError::Internal(_) = http_err {
                        log::error!(ctx:serde = #logging_ctx_ident; "{:?}", exn_err);
                    } else {
                        log::debug!(ctx:serde = #logging_ctx_ident; "{:?}", exn_err);
                    };

                    ::axum::response::IntoResponse::into_response(http_err.to_owned())
                }
            }
        }
    };

    TokenStream::from(quote::quote! { #input_fn })
}
