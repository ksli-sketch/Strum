{ lib, stdenvNoCC, fetchurl, _7zz, release }:
let
  asset = release.darwin.${stdenvNoCC.hostPlatform.system};
in
stdenvNoCC.mkDerivation {
  pname = "strum";
  inherit (release) version;
  src = fetchurl { inherit (asset) url hash; };
  # The DMG is HFS+. 7zz keeps the runtime's symlinks with -snld.
  nativeBuildInputs = [ _7zz ];
  unpackPhase = ''
    runHook preUnpack
    7zz x -snld -y -ounpacked "$src" > /dev/null
    # Extended attributes come out as file:attribute files, which the signature does not cover.
    find unpacked -name '*:com.apple.*' -delete
    runHook postUnpack
  '';
  dontConfigure = true;
  dontBuild = true;
  # Stripping or patching would invalidate the bundle's signature.
  dontFixup = true;
  installPhase = ''
    runHook preInstall
    mkdir -p $out/Applications $out/bin
    cp -R unpacked/Strum/Strum.app $out/Applications/
    # The jpackage launcher finds its runtime relative to its own path, so it is called rather than linked.
    cat > $out/bin/strum <<SH
    #!/bin/sh
    exec "$out/Applications/Strum.app/Contents/MacOS/Strum" "\$@"
    SH
    chmod +x $out/bin/strum
    runHook postInstall
  '';
  meta = {
    description = "YouTube Music desktop client";
    homepage = "https://github.com/Akumaki/Strum";
    license = lib.licenses.gpl3;
    platforms = [ "aarch64-darwin" "x86_64-darwin" ];
    sourceProvenance = [ lib.sourceTypes.binaryNativeCode ];
    mainProgram = "strum";
  };
}
