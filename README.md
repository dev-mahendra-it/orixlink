# OrixLink

Custom **OrixNode** Lavalink v4-compatible audio server (`OrixLink.jar`) with:
- Custom **OrixLink** branding & server banner
- **Built-in self-hosted OrixCipher (`127.0.0.1:8001`)**: Automatically boots and manages [`orix-cipher`](https://github.com/dev-mahendra-it/orix-cipher) inside the container when configured with `http://127.0.0.1:8001` (zero external third-party cipher dependencies, zero Docker/firewall hairpin timeouts)
- Pre-configured YouTube support (`youtube-plugin` + disabled deprecated built-in source `sources.youtube: false`)
- Automated GitHub Actions release builds (`OrixLink.jar`)
- Hosting-ready Pterodactyl (`PTDL_v2`) Eggs included under [`eggs/`](./eggs)

## Pterodactyl Eggs (OrixNode Hosting Ready)
- **All-in-One Audio Node Egg (Recommended)**: [`eggs/egg-orixlink.json`](./eggs/egg-orixlink.json)
- **Standalone Self-Hosted Cipher Egg**: [`eggs/egg-orixcipher.json`](./eggs/egg-orixcipher.json)

### Quick Setup for Hosting Panels
1. Import [`eggs/egg-orixlink.json`](./eggs/egg-orixlink.json) into **Pterodactyl Admin -> Nests -> Import Egg**.
2. Create a server (512 MB+ RAM; 1024 MB recommended). By default `REMOTE_CIPHER_URL` is `http://127.0.0.1:8001`, which runs OrixCipher locally inside the server container automatically.
3. Optional: If you want one shared standalone cipher node for multiple servers, deploy [`OrixCipher`](https://github.com/dev-mahendra-it/orix-cipher) via `eggs/egg-orixcipher.json` behind your domain and point `REMOTE_CIPHER_URL` to it.
