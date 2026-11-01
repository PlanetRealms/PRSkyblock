# Rotating pet equipment preview

The existing `PlayerPetManageGUI` now displays a 36-view rotating item preview in a 3×5 area on the right. It uses the normal `PlayerPet` equipment data and does **not** spawn a ModelEngine entity in an inventory.

## Resource-pack requirement

Install the separate **PRSkyblock pet preview** resource pack alongside your ItemsAdder pack. The item definition is `petpreview:alien_preview`; this is a distinct client-side item model, not a ModelEngine mob. Download the pack accompanying this PR and merge it into the deployed resource pack. Do not enable conflicting old demo packs.

The generated pack contains all 12 alien colors and all 96 skin pieces: Farmer, Fisherman, Miner, and Slayer, each with Head, Torso, Legs, and Shoes in six rarities. Use the finalized v3 alignment-corrected pack (`PRPetPreview-Alignment-v3-1.21.11.zip`) or an equivalent pack regenerated from generator v3.

## Configuration

`plugins/PRSkyblock/pet/preview.json` maps ModelEngine pet IDs to preview color keys and `<skin-set>:<skin-item-id>` to preview layer keys. The bundled default now covers all 12 configured aliens and all 96 available skin pieces. If this file already exists on disk from an earlier installation, replace it with the updated version; the file loader does not overwrite existing configs.

The client item uses `minecraft:custom_model_data.strings` as six entries:

`[pet model key, HEAD layer, TORSO layer, LEGS layer, SHOES layer, view 0..35]`

The view is updated once per server tick only while the manage GUI is open and spinning. Left/right buttons rotate by 10 degrees; the center button pauses/resumes. The preview is a *single* oversize item stack and is never given to the player by the gameplay UI.

The 6-row GUI is configured in `guis/player_pet_manage.json`. Note: a previously generated three-row `plugins/PRSkyblock/guis/player_pet_manage.json` is not overwritten by default-file loading; update it manually to the new version.

## Verification

Run the server with the preview pack and right-click a pet item to open the manage GUI. Equip and unequip pieces from all four skin sets and rarities and verify each preview layer updates. Pause, manually rotate, resume, and close the GUI to ensure the tick task cancels. Verify all 12 pet colors render correctly.
