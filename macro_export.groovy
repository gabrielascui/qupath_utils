// Export Macro Images from Project 
// Gabriel Ascui
// version 0.5 - 23NOV25)
import javax.imageio.ImageIO
import java.awt.image.BufferedImage
import java.awt.image.ColorConvertOp
import java.awt.color.ColorSpace
import java.awt.Graphics2D
// ImageJ tools
import qupath.imagej.tools.IJTools
import ij.plugin.RGBStackMerge
import ij.ImageStack
import ij.ImagePlus
import ij.process.ShortProcessor

// Choose export directory
def exportDir = buildFilePath(PROJECT_BASE_DIR, "macro_exports")
mkdirs(exportDir)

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

print "Found ${slidesMap.size()} unique slides."

// ==== Loop over each slide
slidesMap.each { slideName, entries ->
    print "Processing slide: $slideName"
    
    // Pick the first entry for this slide
    def entry = entries[0]

    // continue with imageName definition
    def imageName = entry.getImageName().replaceAll("[^a-zA-Z0-9.-]", "_")

    // Load image data
    def imageData = entry.readImageData()
    def server = imageData.getServer()
    
    // find the name of the Series 3 macro image
    //print " ${server.getAssociatedImageList()[1]}"
    
    // Get as image into macro
    def macro_name = server.getAssociatedImageList()[1] 
    def macro = server.getAssociatedImage(macro_name)
    
    // RGB stacking (using imageJ plugins)
    // --- EXTRACT PIXELS ---
    def raster = macro.getRaster()
    int w = macro.getWidth()
    int h = macro.getHeight()
    
    // Each channel is 16-bit grayscale
    short[] rData = new short[w*h]
    short[] gData = new short[w*h]
    short[] bData = new short[w*h]

    int idx = 0
    for (int y = 0; y < h; y++) {
        for (int x = 0; x < w; x++) {
            rData[idx] = (short) raster.getSample(x, y, 0)
            gData[idx] = (short) raster.getSample(x, y, 1)
            bData[idx] = (short) raster.getSample(x, y, 2)
            idx++
        }
    }

    // --- Create ImageJ processors ---
    def ipR = new ShortProcessor(w, h, rData, null)
    def ipG = new ShortProcessor(w, h, gData, null)
    def ipB = new ShortProcessor(w, h, bData, null)

    // --- Wrap in ImagePlus objects (required by QuPath's ImageJ) ---
    def impR = new ImagePlus("R", ipR)
    def impG = new ImagePlus("G", ipG)
    def impB = new ImagePlus("B", ipB)

    // --- Merge to RGB ---
    def rgb = RGBStackMerge.mergeChannels([impR, impG, impB] as ImagePlus[], false)

    // --- Get RGB BufferedImage ---
    def rgbImg = rgb.getBufferedImage()

    // Save as TIF, PNG doesn't work for some reason
    def outFile = new File(exportDir, entry.getImageName() + "_RGB.tif")
    ImageIO.write(rgbImg, "tif", outFile)
    print "Saved RGB image to: " + outFile
}

// // ==== Loop over every image in Project ====
// for (entry in getProject().getImageList()) {
    
//     def imageName = entry.getImageName().replaceAll("[^a-zA-Z0-9.-]", "_")

//     // Load image data
//     def imageData = entry.readImageData()
//     def server = imageData.getServer()
    
//     // find the name of the Series 3 macro image
//     //print " ${server.getAssociatedImageList()[1]}"
    
//     // Get as image into macro
//     def macro_name = server.getAssociatedImageList()[1] 
//     def macro = server.getAssociatedImage(macro_name)
    
//     // RGB stacking (using imageJ plugins)
//     // --- EXTRACT PIXELS ---
//     def raster = macro.getRaster()
//     int w = macro.getWidth()
//     int h = macro.getHeight()
    
//     // Each channel is 16-bit grayscale
//     short[] rData = new short[w*h]
//     short[] gData = new short[w*h]
//     short[] bData = new short[w*h]

//     int idx = 0
//     for (int y = 0; y < h; y++) {
//         for (int x = 0; x < w; x++) {
//             rData[idx] = (short) raster.getSample(x, y, 0)
//             gData[idx] = (short) raster.getSample(x, y, 1)
//             bData[idx] = (short) raster.getSample(x, y, 2)
//             idx++
//         }
//     }

//     // --- Create ImageJ processors ---
//     def ipR = new ShortProcessor(w, h, rData, null)
//     def ipG = new ShortProcessor(w, h, gData, null)
//     def ipB = new ShortProcessor(w, h, bData, null)

//     // --- Wrap in ImagePlus objects (required by QuPath's ImageJ) ---
//     def impR = new ImagePlus("R", ipR)
//     def impG = new ImagePlus("G", ipG)
//     def impB = new ImagePlus("B", ipB)

//     // --- Merge to RGB ---
//     def rgb = RGBStackMerge.mergeChannels([impR, impG, impB] as ImagePlus[], false)

//     // --- Get RGB BufferedImage ---
//     def rgbImg = rgb.getBufferedImage()

//     // Save as TIF, PNG doesn't work for some reason
//     def outFile = new File(exportDir, entry.getImageName() + "_RGB.tif")
//     ImageIO.write(rgbImg, "tif", outFile)
//     print "Saved RGB image to: " + outFile

// }











