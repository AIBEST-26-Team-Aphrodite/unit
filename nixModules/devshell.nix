{
  pkgs,
  lib,
  ...
}: {
  packages = with pkgs; [
    curl
    pkg-config
    secretspec
    zlib
    cyrus_sasl

    sqlx-cli

    vue-language-server
  ];

  env = {
    CMAKE_LIBRARY_PATH = "${pkgs.zlib.out}/lib";
    CMAKE_INCLUDE_PATH = "${pkgs.zlib.dev}/include";

    ZLIB_DIR = "${pkgs.zlib.dev}";
    PKG_CONFIG_PATH = "${pkgs.zlib.dev}/lib/pkgconfig:${pkgs.cyrus_sasl.dev}/lib/pkgconfig";
    CPATH = "${lib.makeSearchPathOutput "dev" "include" [pkgs.stdenv.cc.cc pkgs.zlib]}";
  };

  languages.rust = {
    enable = true;
    channel = "stable";
    version = "latest";
  };
  languages.kotlin = {
    enable = true;
    lsp.enable = true;
  };
  languages.typescript = {
    enable = true;
    lsp.enable = true;
  };
  languages.javascript = {
    enable = true;
    lsp.enable = true;
    npm.enable = true;
  };
}
