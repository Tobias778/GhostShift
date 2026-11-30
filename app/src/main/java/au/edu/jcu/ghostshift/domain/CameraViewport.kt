package au.edu.jcu.ghostshift.domain

/**
 * What part of the camera scene is on screen. The scene is a unit square (0..1 in x and y).
 * [cx], [cy] is the point at the centre of the view; [zoom] is how far in we are.
 * At zoom z the view shows a window of size 1/z, so the centre is clamped to keep that
 * window inside the scene. Immutable: every move returns a new viewport.
 */
data class CameraViewport(val cx: Float = 0.5f, val cy: Float = 0.5f, val zoom: Float = 1f) {

    private val half: Float get() = 0.5f / zoom

    private fun clampCentre(v: Float): Float = v.coerceIn(half, 1f - half)

    fun panBy(dx: Float, dy: Float): CameraViewport =
        copy(cx = clampCentre(cx + dx), cy = clampCentre(cy + dy))

    fun zoomBy(factor: Float): CameraViewport {
        val zoomed = copy(zoom = (zoom * factor).coerceIn(MIN_ZOOM, MAX_ZOOM))
        // Re-clamp the centre against the new window size.
        return zoomed.copy(cx = zoomed.clampCentre(cx), cy = zoomed.clampCentre(cy))
    }

    /** You must zoom in before the camera can focus well enough to capture. */
    val canCapture: Boolean get() = zoom >= CAPTURE_ZOOM

    companion object {
        const val MIN_ZOOM = 1f
        const val MAX_ZOOM = 4f
        const val CAPTURE_ZOOM = 1.8f

        /** The camera opens slightly zoomed in, so the pan controls have room to move. */
        const val START_ZOOM = 1.6f
    }
}
