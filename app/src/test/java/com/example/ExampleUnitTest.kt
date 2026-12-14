package com.example

import com.example.model.SandboxModEffect
import com.example.model.WorldPreset
import com.example.sandbox.SandboxPhysics
import com.example.sandbox.SandboxState
import com.example.sandbox.WorldGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun worldGenerator_populatesAllPresets() {
        WorldPreset.entries.forEach { preset ->
            val blocks = WorldGenerator.generate(preset)
            assertTrue("Expected non-empty blocks for $preset", blocks.isNotEmpty())
        }
    }

    @Test
    fun moonGravityMod_increasesJumpVelocity() {
        val initial = SandboxState(
            preset = WorldPreset.FLAT_STUDIO,
            blocks = WorldGenerator.generate(WorldPreset.FLAT_STUDIO),
            playerX = 4.5f,
            playerY = 2.0f,
            playerZ = 4.5f,
            isGrounded = true
        )
        val normalJump = SandboxPhysics.step(initial, 0f, 0f, jumpPressed = true, emptySet())
        val moonJump = SandboxPhysics.step(
            initial,
            0f,
            0f,
            jumpPressed = true,
            setOf(SandboxModEffect.MOON_GRAVITY)
        )
        assertTrue(moonJump.playerVy > normalJump.playerVy)
    }
}
