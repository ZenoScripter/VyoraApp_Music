# Download Vyora Desktop

Windows and Linux run the same Desktop app: the same interface, 47 languages,
preferred 320 kbps audio, optional FLAC, library, downloads, lyrics, and queue.

Android, Windows, and Linux downloads publish together under the shared `v<version>`
release tag on [GitHub Releases](https://github.com/ZenoScripter/Vyora/releases/latest).

| System | Download | Installation |
|---|---|---|
| Windows 11 / 10, x64 | [Latest release](https://github.com/ZenoScripter/Vyora/releases/latest) | MSI or EXE installer; ZIP for portable use |
| Ubuntu / Debian, x64 | [Latest release](https://github.com/ZenoScripter/Vyora/releases/latest) | Download the DEB asset and install with `sudo apt install ./VYORA-Linux-*-x64.deb` |
| Fedora / RPM-based Linux, x64 | [Latest release](https://github.com/ZenoScripter/Vyora/releases/latest) | Download the RPM asset and install with `sudo dnf install ./VYORA-Linux-*-x64.rpm`; VLC comes from the Fedora repositories |
| Any Linux desktop with Flatpak, x64 | [Latest release](https://github.com/ZenoScripter/Vyora/releases/latest) | Download the `.flatpak` asset and install with `flatpak install --user ./VYORA-Linux-*-x64.flatpak` |
| Other Linux desktops, x64 | [Latest release](https://github.com/ZenoScripter/Vyora/releases/latest) | Install VLC, extract the `tar.gz` archive, then run `Vyora/bin/Vyora` |

Each package includes a SHA-256 sidecar. The portable builds include their Java
runtime and require system libVLC. The Flatpak bundle includes libVLC. Linux desktop media controls use MPRIS/D-Bus;
tray availability depends on the desktop environment. Without a supported tray,
closing the window exits the app rather than leaving an inaccessible window.

See [Desktop setup and build instructions](../desktop/README.md) for details.

The download badge shows the Windows logo alongside [Tux](https://commons.wikimedia.org/wiki/File:Tux.png), the Linux mascot created by Larry Ewing with The GIMP.
