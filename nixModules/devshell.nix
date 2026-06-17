{pkgs, ...}: {
  packages = with pkgs; [
    curl
    pkg-config
    secretspec
  ];

  languages.rust = {
    enable = true;
    channel = "stable";
    version = "latest";
  };
  languages.go = {
    enable = true;
    delve.enable = true;
    lsp.enable = true;
    version = "1.26.0";
  };
  languages.kotlin = {
    enable = true;
    lsp.enable = true;
  };
}
