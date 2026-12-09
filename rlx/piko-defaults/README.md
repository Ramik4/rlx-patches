# RLX default settings of Piko's Instagram and X

The settings RLX gives Piko's Instagram and X patches, exported from the apps with Piko 3.12.0
(RLX 2.6.6). **Not applied yet**: they are the source for the RLX default settings of these apps
(the import on the first start of the app is still to be written).

- [`instagram.xml`](instagram.xml): Instagram, in the format of Piko's Instagram backup (the
  settings XML). Left out of the export: the state the app keeps for itself (`*_migrated`,
  `*_initialized`, `*_synchronized`, `first_time_piko`), the backup and the download time of the
  recommended flags, and the stories marked as seen (`marked_story_keys_v2`, account data).
- [`x.json`](x.json): X, in the format of Piko's X backup.

Notes:

- `newx.content.hidden_drawer_items` partly names drawer items by resource id
  (`RESOURCE_STRING_7F14…`); those ids can change with the X version.
- The download folders are the shared `Download/Instagram`, `Pictures/Twitter` and
  `Download/Twitter` folders; Android asks for access to a folder the first time it is used.
