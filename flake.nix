{
  description = "DrivenByMoss - Bitwig Studio controller extensions";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
  };

  outputs =
    { nixpkgs, ... }:
    let
      system = "x86_64-linux";
      pkgs = nixpkgs.legacyPackages.${system};
      jdk = pkgs.jdk21;
    in
    {
      devShells.${system}.default = pkgs.mkShell {
        packages = [
          jdk
          pkgs.maven
          pkgs.git
        ];

        JAVA_HOME = "${jdk}";

        shellHook = ''
          echo "DrivenByMoss development shell"
          echo "  Java:  $(java -version 2>&1 | head -n 1)"
          echo "  Maven: $(mvn --version | head -n 1)"
          echo
          echo "Build:   mvn clean install package -Dbitwig.extension.directory=target"
          echo "Install: mvn clean install -Dbitwig.extension.directory=\"$HOME/Bitwig Studio/Extensions\""
        '';
      };
    };
}
