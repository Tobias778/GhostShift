package au.edu.jcu.ghostshift.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraViewportTest {

    @Test
    fun atZoomOne_centreIsLockedToTheMiddle() {
        // The whole scene fills the view, so there's nowhere to pan.
        val v = CameraViewport().panBy(0.4f, -0.4f)
        assertEquals(0.5f, v.cx, 0.0001f)
        assertEquals(0.5f, v.cy, 0.0001f)
    }

    @Test
    fun panningIsClampedInsideTheScene() {
        val v = CameraViewport(zoom = 2f).panBy(1f, 1f) // try to pan way past the edge
        // At zoom 2 the window half-size is 0.25, so the centre can't exceed 0.75.
        assertEquals(0.75f, v.cx, 0.0001f)
        assertEquals(0.75f, v.cy, 0.0001f)
    }

    @Test
    fun zoomIsClampedToRange() {
        assertEquals(CameraViewport.MAX_ZOOM, CameraViewport().zoomBy(100f).zoom, 0.0001f)
        assertEquals(CameraViewport.MIN_ZOOM, CameraViewport(zoom = 2f).zoomBy(0.01f).zoom, 0.0001f)
    }

    @Test
    fun zoomingOut_recentresSoWindowStaysInsideScene() {
        val v = CameraViewport(cx = 0.75f, cy = 0.75f, zoom = 2f).zoomBy(0.01f) // back to zoom 1
        assertEquals(0.5f, v.cx, 0.0001f)
        assertEquals(0.5f, v.cy, 0.0001f)
    }

    @Test
    fun canCapture_onlyWhenZoomedInEnough() {
        assertFalse(CameraViewport(zoom = 1f).canCapture)
        assertTrue(CameraViewport(zoom = CameraViewport.CAPTURE_ZOOM).canCapture)
    }
}
