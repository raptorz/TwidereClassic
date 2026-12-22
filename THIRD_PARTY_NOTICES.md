# Third-party source and licensing

TwidereClassic is derived from [Twidere Android](https://github.com/TwidereProject/Twidere-Android). Its application code is licensed under GPL-3.0-or-later. The original copyright and license statements remain in the source files.

| Component | Source / version | License information |
| --- | --- | --- |
| `twidere.component.common` | Original Twidere Android common component | [Apache-2.0](twidere.component.common/LICENSE.txt) |
| `third-party/image-cropper` | [ArthurHub Android-Image-Cropper 2.8.0](https://github.com/ArthurHub/Android-Image-Cropper/tree/77b8f0326dc7ac208866275dcb596c4a980db6ad) | [Apache-2.0](third-party/image-cropper/LICENSE.txt) |
| `media-viewer` | [MediaViewerLibrary](https://github.com/raptorz/MediaViewerLibrary/tree/e875fbf008979eebb84cb648297810f9e199a8ff), inherited from the original Twidere project and adapted here | Original source headers are retained; `AbsMediaViewerActivity.kt` contains an Apache-2.0 notice. The upstream library does not contain a repository-wide license file. The licensing of files without a license notice needs confirmation from their copyright holders. |

The remaining Gradle dependencies are resolved from Maven Central, Google Maven, JitPack, the Gradle Plugin Portal, and the CommonsWare repository. Their exact coordinates and versions are declared in the module Gradle files. Each dependency retains its own license.
