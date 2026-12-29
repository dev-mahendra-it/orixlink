# OrixLink

Custom **OrixNode** Lavalink v4-compatible audio server (`OrixLink.jar`) maintained by **Mahendra (OrixNode)** with:
- Custom **OrixLink** branding & startup banner
- **Built-in self-hosted OrixCipher (`127.0.0.1:8001`)**: Automatically boots and manages [`orix-cipher`](https://github.com/dev-mahendra-it/orix-cipher) inside the container when configured with `http://127.0.0.1:8001` (zero external third-party cipher dependencies, zero Docker/firewall hairpin timeouts)
- Pre-configured **YouTube & YouTube Music** support (`youtube-plugin` + disabled deprecated built-in source `sources.youtube: false`)
- Pre-configured **Spotify** support via **LavaSrc** (`lavasrc-plugin` + anonymous Partner API fallback + optional Spotify `clientId`/`clientSecret`)
- Automated GitHub Actions release builds (`OrixLink.jar`)
- Hosting-ready Pterodactyl (`PTDL_v2`) Eggs included under [`eggs/`](./eggs)

## Pterodactyl Eggs (OrixNode Hosting Ready)
- **All-in-One Audio Node Egg (Recommended)**: [`eggs/egg-orixlink.json`](./eggs/egg-orixlink.json)
- **Standalone Self-Hosted Cipher Egg**: [`eggs/egg-orixcipher.json`](./eggs/egg-orixcipher.json)

### Quick Setup for Hosting Panels
1. Import [`eggs/egg-orixlink.json`](./eggs/egg-orixlink.json) into **Pterodactyl Admin -> Nests -> Import Egg**.
2. Create a server (`512 MB+` RAM; `1024 MB` recommended). By default `REMOTE_CIPHER_URL` is `http://127.0.0.1:8001`, which runs OrixCipher locally inside the container automatically, and Spotify is enabled via `LavaSrc` (`SPOTIFY_ENABLED=true`).
3. Optional: Set `SPOTIFY_CLIENT_ID` and `SPOTIFY_CLIENT_SECRET` in Startup Variables if you want dedicated Spotify Developer API credentials instead of the anonymous Partner API fallback.
4. Optional: If you want one shared standalone cipher node for multiple servers, deploy [`OrixCipher`](https://github.com/dev-mahendra-it/orix-cipher) via `eggs/egg-orixcipher.json` behind your domain and point `REMOTE_CIPHER_URL` to it.

## License
- **OrixLink**: [MIT License](./LICENSE) — `Copyright (c) 2026 Mahendra (OrixNode)`, derived from upstream Lavalink (`Copyright (c) 2021 Freya Arbjerg and contributors`).
