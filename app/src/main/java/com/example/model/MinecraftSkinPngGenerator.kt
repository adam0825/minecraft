package com.example.model

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor

/**
 * Generates a standard 64x64 Minecraft Java/Bedrock format PNG skin file
 * with UV-mapped Head, Torso, Arms, Legs, and Helmet overlay regions.
 */
object MinecraftSkinPngGenerator {

    fun generateSkinBitmap(skin: VoxelSkin): Bitmap {
        val bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(AndroidColor.TRANSPARENT)

        val skinCol = skin.skinTone.toInt()
        val hairCol = skin.hairColor.toInt()
        val shirtCol = skin.shirtColor.toInt()
        val accentCol = skin.accentColor.toInt()
        val pantsCol = skin.pantsColor.toInt()
        val shoeCol = skin.shoeColor.toInt()
        val eyeCol = skin.eyeColor.toInt()

        // 1. Head base (8x8x8 cube UV at (0,0)-(32,16))
        fillRect(bitmap, 8, 0, 8, 8, hairCol)   // Head Top
        fillRect(bitmap, 16, 0, 8, 8, skinCol)  // Head Bottom
        fillRect(bitmap, 0, 8, 8, 8, hairCol)   // Head Right
        fillRect(bitmap, 8, 8, 8, 8, skinCol)   // Head Front
        fillRect(bitmap, 16, 8, 8, 8, hairCol)  // Head Left
        fillRect(bitmap, 24, 8, 8, 8, hairCol)  // Head Back

        // Hairline & face details on Head Front (8..15, 8..15)
        fillRect(bitmap, 8, 8, 8, 2, hairCol)
        if (skin.hasHood) {
            fillRect(bitmap, 8, 8, 8, 2, shirtCol)
            fillRect(bitmap, 8, 10, 1, 6, shirtCol)
            fillRect(bitmap, 15, 10, 1, 6, shirtCol)
        }
        // Eyes
        bitmap.setPixel(10, 11, AndroidColor.WHITE)
        bitmap.setPixel(11, 11, eyeCol)
        bitmap.setPixel(13, 11, eyeCol)
        bitmap.setPixel(14, 11, AndroidColor.WHITE)
        // Mouth/chin shading
        fillRect(bitmap, 11, 14, 2, 1, darken(skinCol, 0.82f))

        // Overlay Hat/Visor/Crown (32,0)-(64,16)
        if (skin.hasVisor) {
            fillRect(bitmap, 40, 11, 8, 2, accentCol)
            fillRect(bitmap, 32, 11, 8, 1, accentCol)
            fillRect(bitmap, 48, 11, 8, 1, accentCol)
        }
        if (skin.hasCrown) {
            fillRect(bitmap, 40, 8, 8, 2, accentCol)
            bitmap.setPixel(41, 7, accentCol)
            bitmap.setPixel(43, 7, accentCol)
            bitmap.setPixel(44, 7, accentCol)
            bitmap.setPixel(46, 7, accentCol)
        }

        // 2. Torso (8x12x4 UV at (16,16)-(40,32))
        fillRect(bitmap, 20, 16, 8, 4, shirtCol)              // Top
        fillRect(bitmap, 28, 16, 8, 4, darken(shirtCol, 0.8f)) // Bottom
        fillRect(bitmap, 16, 20, 4, 12, darken(shirtCol, 0.9f)) // Right
        fillRect(bitmap, 20, 20, 8, 12, shirtCol)             // Front
        fillRect(bitmap, 28, 20, 4, 12, darken(shirtCol, 0.9f)) // Left
        fillRect(bitmap, 32, 20, 8, 12, darken(shirtCol, 0.85f)) // Back
        // Chest emblem & belt
        fillRect(bitmap, 22, 22, 4, 3, accentCol)
        fillRect(bitmap, 20, 30, 8, 2, darken(pantsCol, 0.75f))

        // 3. Right Arm (40,16)-(56,32) and Left Arm (32,48)-(48,64)
        drawLimb(bitmap, 40, 16, shirtCol, skinCol, accentCol, isArm = true)
        drawLimb(bitmap, 32, 48, shirtCol, skinCol, accentCol, isArm = true)

        // 4. Right Leg (0,16)-(16,32) and Left Leg (16,48)-(32,64)
        drawLimb(bitmap, 0, 16, pantsCol, shoeCol, accentCol, isArm = false)
        drawLimb(bitmap, 16, 48, pantsCol, shoeCol, accentCol, isArm = false)

        return bitmap
    }

    private fun drawLimb(
        bitmap: Bitmap,
        x0: Int,
        y0: Int,
        upperColor: Int,
        lowerColor: Int,
        accentColor: Int,
        isArm: Boolean
    ) {
        fillRect(bitmap, x0 + 4, y0, 4, 4, upperColor)
        fillRect(bitmap, x0 + 8, y0, 4, 4, lowerColor)
        val upperH = if (isArm) 6 else 9
        val lowerH = 12 - upperH
        for (colOffset in listOf(0, 4, 8, 12)) {
            val shade = if (colOffset == 4) 1.0f else 0.88f
            fillRect(bitmap, x0 + colOffset, y0 + 4, 4, upperH, darken(upperColor, shade))
            fillRect(bitmap, x0 + colOffset, y0 + 4 + upperH, 4, lowerH, darken(lowerColor, shade))
        }
        // Cuff / knee accent stripe
        fillRect(bitmap, x0 + 4, y0 + 4 + upperH - 1, 4, 1, accentColor)
    }

    private fun fillRect(bitmap: Bitmap, x: Int, y: Int, w: Int, h: Int, color: Int) {
        val maxX = (x + w).coerceAtMost(bitmap.width)
        val maxY = (y + h).coerceAtMost(bitmap.height)
        for (px in x.coerceAtLeast(0) until maxX) {
            for (py in y.coerceAtLeast(0) until maxY) {
                bitmap.setPixel(px, py, color)
            }
        }
    }

    private fun darken(color: Int, factor: Float): Int {
        val a = AndroidColor.alpha(color)
        val r = (AndroidColor.red(color) * factor).toInt().coerceIn(0, 255)
        val g = (AndroidColor.green(color) * factor).toInt().coerceIn(0, 255)
        val b = (AndroidColor.blue(color) * factor).toInt().coerceIn(0, 255)
        return AndroidColor.argb(a, r, g, b)
    }
}
