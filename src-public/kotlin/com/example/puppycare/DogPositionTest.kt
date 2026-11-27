package com.example.puppycare

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DogPositionTest {

    @Test
    fun clampDogPosition_keepsDogInsideRoomSafeBounds() {
        val topLeft = PetHelper.clampDogPosition(
            targetX = -50f,
            targetY = 10f,
            stageWidth = 210f,
            stageHeight = 210f,
            minX = 8f,
            maxRight = 1072f,
            minY = 240f,
            maxBottom = 1800f
        )
        assertEquals(8f, topLeft.x, 0.01f)
        assertEquals(240f, topLeft.y, 0.01f)

        val bottomRight = PetHelper.clampDogPosition(
            targetX = 1200f,
            targetY = 2200f,
            stageWidth = 210f,
            stageHeight = 210f,
            minX = 8f,
            maxRight = 1072f,
            minY = 240f,
            maxBottom = 1800f
        )
        assertEquals(862f, bottomRight.x, 0.01f)
        assertEquals(1590f, bottomRight.y, 0.01f)
    }

    @Test
    fun normalizeAndDenormalize_preservesSpotAndClampsOnPanelExpand() {
        val norm = PetHelper.normalizeDogPosition(
            x = 760f,
            y = 1950f,
            stageWidth = 210f,
            stageHeight = 210f,
            minX = 8f,
            maxRight = 1072f,
            minY = 240f,
            roomBottom = 2250f
        )
        assertTrue(norm.x in 0f..1f)
        assertTrue(norm.y in 0f..1f)

        val expanded = PetHelper.denormalizeDogPosition(
            normX = norm.x,
            normY = norm.y,
            stageWidth = 210f,
            stageHeight = 210f,
            minX = 8f,
            maxRight = 1072f,
            minY = 240f,
            roomBottom = 2250f,
            currentBottomLimit = 1800f
        )
        assertEquals(760f, expanded.x, 0.5f)
        assertEquals(1590f, expanded.y, 0.5f)

        val minimized = PetHelper.denormalizeDogPosition(
            normX = norm.x,
            normY = norm.y,
            stageWidth = 210f,
            stageHeight = 210f,
            minX = 8f,
            maxRight = 1072f,
            minY = 240f,
            roomBottom = 2250f,
            currentBottomLimit = 2250f
        )
        assertEquals(760f, minimized.x, 0.5f)
        assertEquals(1950f, minimized.y, 0.5f)
    }
}
