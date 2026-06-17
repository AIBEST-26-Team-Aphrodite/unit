{pkgs, ...}: {
  services.postgres = {
    enable = true;
    initialDatabases = [
      {
        name = "unit";
        user = "unit";
        pass = "unit";
      }
    ];
  };
}
