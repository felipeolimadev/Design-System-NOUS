package com.felipeserver.nous.designsystem.spatial

import com.felipeserver.nous.designsystem.foundation.NousProductProfile
import org.junit.Assert.*
import org.junit.Test

class SpatialRolePolicyTest {
    @Test fun allTwelvePairsHaveDeterministicSafeRoles() {
        assertEquals(12, SpatialDirection.entries.size * NousProductProfile.entries.size)
        for (direction in SpatialDirection.entries) for (product in NousProductProfile.entries) {
            val roles = SpatialRolePolicy.resolve(direction, product)
            assertEquals(roles, SpatialRolePolicy.resolve(direction, product))
            assertEquals(SpatialArtPolicy.resolve(direction, product), roles.art)
            assertEquals(SpatialMaterial.Paper, roles.material(SpatialLayer.Canvas))
            assertEquals(SpatialMaterial.Porcelain, roles.material(SpatialLayer.Content))
            assertEquals(SpatialMaterial.Porcelain, roles.material(SpatialLayer.Transient))
            assertTrue(roles.navigationRadius in 12..28)
            assertTrue(roles.contextualRadius in 12..28)
            assertTrue(roles.feedbackMillis in 100..160)
            assertTrue(roles.transitionMillis in 180..260)
            assertTrue(roles.expansionMillis in 300..450)
            SpatialMotionPhase.entries.forEach { phase ->
                assertEquals(0, roles.duration(phase, true))
                assertTrue(roles.duration(phase) > 0)
            }
        }
    }
    @Test fun approvedProductDirectionsAreDistinct() {
        val hub = SpatialRolePolicy.resolve(SpatialDirection.Editorial, NousProductProfile.Workspace)
        val orbit = SpatialRolePolicy.resolve(SpatialDirection.Spatial, NousProductProfile.Utility)
        val folio = SpatialRolePolicy.resolve(SpatialDirection.Editorial, NousProductProfile.Editorial)
        val lens = SpatialRolePolicy.resolve(SpatialDirection.Tactile, NousProductProfile.Immersive)
        assertEquals(SpatialMaterial.Porcelain, hub.navigationMaterial)
        assertEquals(SpatialMaterial.Frost, orbit.navigationMaterial)
        assertEquals(SpatialMaterial.Optical, orbit.contextualMaterial)
        assertEquals(SpatialMaterial.Frost, folio.contextualMaterial)
        assertEquals(SpatialMaterial.Porcelain, lens.contextualMaterial)
        assertTrue(lens.transitionMillis < hub.transitionMillis)
        assertTrue(hub.transitionMillis < orbit.transitionMillis)
    }
    @Test fun immersiveNeverRequiresOpticsEvenWhenDirectionChanges() {
        SpatialDirection.entries.forEach {
            val roles = SpatialRolePolicy.resolve(it, NousProductProfile.Immersive)
            assertEquals(SpatialMaterial.Porcelain, roles.navigationMaterial)
            assertEquals(SpatialMaterial.Porcelain, roles.contextualMaterial)
            assertTrue(roles.navigationRadius <= 16)
        }
    }
}
