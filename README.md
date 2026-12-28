# OrixLink

Custom **OrixNode** Lavalink v4-compatible audio server (`OrixLink.jar`) with:
- Custom **OrixLink** branding & server banner
- Pre-configured YouTube support (`youtube-plugin` + disabled deprecated built-in source)
- Built for self-hosted **OrixCipher** (`dev-mahendra-it/orix-cipher`) with zero third-party cipher dependencies
- Automated GitHub Actions release builds (`OrixLink.jar`)
- Hosting-ready Pterodactyl (`PTDL_v2`) Eggs included under [`eggs/`](./eggs)

## Pterodactyl Eggs (OrixNode Hosting Ready)
- **Audio Node Egg**: [`eggs/egg-orixlink.json`](./eggs/egg-orixlink.json)
- **Self-Hosted Cipher Egg**: [`eggs/egg-orixcipher.json`](./eggs/egg-orixcipher.json)

### Quick Setup for Hosting Panels
1. Deploy [`OrixCipher`](https://github.com/dev-mahendra-it/orix-cipher) using `eggs/egg-orixcipher.json` on your node.
2. Import `eggs/egg-orixlink.json` into Pterodactyl Admin -> Nests -> Import Egg.
3. Set `REMOTE_CIPHER_URL` to your own OrixCipher endpoint (and `ORIXLINK_PASSWORD` per client server).
