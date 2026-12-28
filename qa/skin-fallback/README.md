# Skin fallback integration QA (1.1.3)

The production JAR is built and preserved before a test-only companion fixture is installed in the Gradle development client. The fixture starts a real local Minecraft world, gives the local player named Totems of Undying through the integrated server, and observes successful calls to the add-on renderer in both first and third person. It does not get packaged into any release JAR.

## Verified cases (12 per loader/version)

- Both poses of a public classic player skin (jeb_).
- Both poses of a public slim player skin (Dream), including the older seated tag `| cpm | k`.
- Both poses of a nonexistent profile, which use Steve or Alex.
- Both poses with a real CPM model definition loaded through CPM's model loader.
- Both custom CPM pose presets with animation time progressing.
- Both custom CPM pose presets with animations disabled, checking that the animation is invoked at time zero.

For every case, the matching named item is rendered in a live integrated world from first and third person. For ordinary skins, the checks assert the actual loaded skin texture identifiers, matching skin between both poses, distinct different-player skins and correct arm model. They also check the vanilla avatar passenger state or legacy seated/standing leg angles. For CPM models, a small synthetic valid CPM definition is constructed using CPM's own serialization and model loader; the custom-animation checks exercise the actual CPM animation engine and preset selection. The fixture exits normally and saves the test world after all cases pass.

This is an automated development-client integration test of the production code with test-only observation, not an independently visual comparison of exported custom models or a launch of the remapped release JAR. Multiplayer and frame/ground/inventory visuals were not separately verified in this run. Release archives were independently reopened, CRC-checked and inspected to ensure the test fixture was not packaged.

## Reproduction

Use the manually dispatched **Skin fallback in-world QA** workflow. It runs each of the 11 supported combinations sequentially. The workflow preserves the release JAR before instrumentation; the QA script copies its mixin into the temporary build tree, prepares a non-audio asset cache and uses Xvfb or Mesa/EGL with SDL's offscreen driver (Minecraft 26.3). Only the required UI and font assets are fetched, not audio assets. The game logs `MTD-QA: ALL_CASES_PASS count=12` on success.

## Results

All 11 combinations reported 12/12 passing cases (132 total), with the dependencies listed in the [installation instructions](../../README.md).

| Loader and Minecraft | Test run | Release JAR SHA-256 |
| --- | --- | --- |
| fabric-1.20.1 | [PASS](https://github.com/AdminDDM/CPM-for-My-Totem-Dolls/actions/runs/52404681044) | `1392bcffdbca1d91cb6a285f040731719f45d26b6e95018154b1ceeccc0babf2` |
| fabric-1.21.1 | [PASS](https://github.com/AdminDDM/CPM-for-My-Totem-Dolls/actions/runs/52404681044) | `76502cbe89b01a7856a0b5bddfff165c686be6c51fc87fc8262835938b5a6d27` |
| fabric-1.21.11 | [PASS](https://github.com/AdminDDM/CPM-for-My-Totem-Dolls/actions/runs/52404681044) | `1dade30cfdefbd2fb771cb50b1859e678497474fbc3b9ee121d7c1a5e250d0d0` |
| fabric-26.1.2 | [PASS](https://github.com/AdminDDM/CPM-for-My-Totem-Dolls/actions/runs/52404077082) | `b8f2cb229c14f130c9b7bbc3ea153d7e4522269de1782dfff08128aef11a9c90` |
| fabric-26.2 | [PASS](https://github.com/AdminDDM/CPM-for-My-Totem-Dolls/actions/runs/52404681044) | `4ddaeb187a3853cdadc800621fa533a049cf57a6b374c766f6171b2f1f7c4950` |
| fabric-26.3 | [PASS](https://github.com/AdminDDM/CPM-for-My-Totem-Dolls/actions/runs/52411452172) | `790025ea4f613e9692723bdf3001395c9aeb59d344600116b4f855c780faa5af` |
| forge-1.20.1 | [PASS](https://github.com/AdminDDM/CPM-for-My-Totem-Dolls/actions/runs/52408988941) | `8f8431a7bd5623283202649888f5f378f50b7439ab5d6fc159ff87416668f4d5` |
| neoforge-1.21.1 | [PASS](https://github.com/AdminDDM/CPM-for-My-Totem-Dolls/actions/runs/52408988941) | `5fb3de87c86f37e8c9f0084c65ed0119cde348f226ac5901df15dbf08ccb6714` |
| neoforge-26.1.2 | [PASS](https://github.com/AdminDDM/CPM-for-My-Totem-Dolls/actions/runs/52408988941) | `ec1b3c27fb73ac6967f077edb59c47866bb890cb1e78f80d41eb462580f42cf7` |
| neoforge-26.2 | [PASS](https://github.com/AdminDDM/CPM-for-My-Totem-Dolls/actions/runs/52408988941) | `385a75b1b014ee27204d44c2c2a979a0cef0a195d3c91108d4606486c59a43f7` |
| neoforge-26.3 | [PASS](https://github.com/AdminDDM/CPM-for-My-Totem-Dolls/actions/runs/52411452172) | `0be24f9bd51c7a7ac620372eef82648bf18b7a4300027be7b8d3eb4c2103c1e5` |
