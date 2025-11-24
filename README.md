# QuPath Utilities

Ulitilities scripts for QuPath scripting.

1. Extract Macro Images from .czi files

This script extracts the associated images to all the images in a QuPath project. As default, it save all files in a `macro_exports` directory in the project directory. 

```
macro_export.groovy
```

To be implemented: generate these images by slide and not per region.

```{groovy}
// Group images by slide name
def slidesMap = [:]  // Map<String, List<ProjectImageEntry>>
for (ProjectImageEntry entry : project.getImageList()) {
    // Remove region suffix (assumes " - Region X" naming)
    def slideName = entry.getImageName().replaceAll(/ - Region \d+$/, "")
    if (!slidesMap.containsKey(slideName)) {
        slidesMap[slideName] = []
    }
    slidesMap[slideName] << entry
}
```