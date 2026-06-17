{pkgs, ...}: {
  packages = with pkgs; [
    curl
    pkg-config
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
}
