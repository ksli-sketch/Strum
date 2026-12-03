# Install on macOS

## Download

Choose the ARM64 DMG for Apple Silicon or x64 for Intel from [the download channels](README.md#get-the-package). Packaging runs on macOS 15; compatibility with older systems needs platform verification. The package includes Java.

## Install and verify

1. [Verify the checksum](README.md#verify-a-download).
2. Open the DMG and drag Strum to Applications.
3. Eject the image and open Strum.
4. If macOS blocks the unsigned app, use its per-app Open Anyway option only after verifying the download. Follow Apple's instructions.
5. Check playback, login and credential restoration after restart.

Packages are unsigned and unnotarized. Do not disable Gatekeeper globally.

## Homebrew

The Strum tap installs the matching DMG for your Mac and follows stable releases:

```sh
brew trust akumaki/tap
brew install --cask akumaki/tap/strum
brew install akumaki/tap/strum
```

Homebrew only installs from trusted taps, so `brew trust` is needed once.

The cask installs Strum.app. The formula adds a `strum` command that launches the installed app. Update the cask with `brew upgrade --cask strum`, or the formula with `brew upgrade strum`. The first launch still needs Open Anyway as in step 4. `brew uninstall --zap --cask strum` also deletes settings, the library database and downloads, so export a backup first.

## Nix

The repository flake packages the release DMG for Apple Silicon and Intel Macs:

```sh
nix run github:Akumaki/Strum
nix profile install github:Akumaki/Strum
```

The profile gets `Applications/Strum.app` and a `strum` command. To use it from a nix-darwin or Home Manager configuration, add `github:Akumaki/Strum` as an input and include `inputs.strum.packages.${pkgs.stdenv.hostPlatform.system}.default` in your packages. The flake follows the latest stable release; run `nix flake update strum` or `nix profile upgrade` to update.

## Update and uninstall

Back up and quit before replacing the app in Applications. Deleting the app leaves profile data, Keychain credentials and music outside it. Sign out before removing credentials and preserve backups before clearing data.

## Common problems

For architecture or launch failure, confirm the DMG matches the processor and collect the [desktop log](../desktop.md#logs-and-profiling). For credential problems, check [Keychain recovery](../desktop.md#credentials-and-settings-files) before deleting files.
