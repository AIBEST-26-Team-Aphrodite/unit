{...}: {
  git-hooks.hooks = {
    shellcheck.enable = true;
    mdsh.enable = true;
    rustfmt.enable = true;
    clippy.enable = true;
    gofmt.enable = true;
    checkmake.enable = true;
  };
}
