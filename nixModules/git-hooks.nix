{...}: {
  git-hooks.hooks = {
    shellcheck.enable = true;
    mdsh.enable = true;
    rustfmt = {
      enable = true;
      entry = "cargo fmt --manifest-path src/rust/Cargo.toml --all -- --check";
      files = "^src/rust/.*\\.rs$";
    };

    clippy = {
      enable = true;
      entry = "cargo clippy --manifest-path src/rust/Cargo.toml --all-targets --all-features -- -D warnings";
      files = "^src/rust/.*\\.rs$";
    };
    gofmt.enable = true;
    checkmake.enable = true;
  };
}
