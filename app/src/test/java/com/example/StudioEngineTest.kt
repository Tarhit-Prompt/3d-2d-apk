package com.example

import com.example.engine.CameraMath
import com.example.engine.MeshFactory
import com.example.model.CameraAnimationState
import com.example.model.CameraMovementPreset
import com.example.model.CameraRigState
import com.example.model.ObjectType
import com.example.model.SceneObject
import com.example.model.StudioUiState
import com.example.model.Transform3D
import com.example.model.TransformTool
import com.example.model.Vec3
import com.example.viewmodel.StudioViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioEngineTest {

    @Test
    fun `2d image quad sits flush on Y equals 0`() {
        val quad = MeshFactory.createImageQuad(aspectRatio = 16f / 9f)
        assertEquals(0f, quad.minBounds.y, 1e-5f)
        assertTrue(quad.maxBounds.y > 1.5f)
    }

    @Test
    fun `camera easeInOutCubic starts and ends smoothly`() {
        assertEquals(0f, CameraMath.easeInOutCubic(0f), 1e-5f)
        assertEquals(0.5f, CameraMath.easeInOutCubic(0.5f), 1e-5f)
        assertEquals(1f, CameraMath.easeInOutCubic(1f), 1e-5f)
    }

    @Test
    fun `camera subject tracking computes combined multi-selection bounding center`() {
        val obj1 = SceneObject(
            id = "a",
            name = "A",
            type = ObjectType.CUBE,
            transform = Transform3D(position = Vec3(-2f, 0f, 0f))
        )
        val obj2 = SceneObject(
            id = "b",
            name = "B",
            type = ObjectType.CUBE,
            transform = Transform3D(position = Vec3(2f, 0f, 0f))
        )
        val state = StudioUiState(
            objects = listOf(obj1, obj2),
            selectedIds = setOf("a", "b")
        )
        val center = state.combinedSelectionCenter()
        assertNotNull(center)
        assertEquals(0f, center!!.x, 1e-3f)
        assertEquals(0.5f, center.y, 1e-3f)
        assertEquals(0f, center.z, 1e-3f)

        val trackedRig = CameraMath.applyAnimation(
            base = CameraRigState(),
            anim = CameraAnimationState(
                isPlaying = true,
                preset = CameraMovementPreset.ORBIT_360,
                subjectTracking = true,
                progress = 0.5f
            ),
            trackingTarget = center
        )
        assertEquals(0f, trackedRig.panX, 1e-3f)
        assertEquals(0.5f, trackedRig.panY, 1e-3f)
        assertEquals(218f, trackedRig.azimuthDeg, 1e-2f)
    }

    @Test
    fun `viewmodel toggles transform tools and keeps 2d shadows disabled by default`() {
        val vm = StudioViewModel()
        val initial = vm.uiState.value
        assertEquals(TransformTool.MOVE, initial.activeTool)
        assertFalse(initial.renderSettings.image2dShadows)

        vm.toggleTransformTool(TransformTool.MOVE)
        assertEquals(TransformTool.NONE, vm.uiState.value.activeTool)

        vm.toggleTransformTool(TransformTool.ROTATE)
        assertEquals(TransformTool.ROTATE, vm.uiState.value.activeTool)
    }

    @Test
    fun `zoom out and back in never locks and ignores invalid scale factors`() {
        val vm = StudioViewModel()
        val initialDist = vm.uiState.value.editorCamera.distance

        // Zoom out past old 45f limit
        repeat(15) { vm.zoomActiveCamera(1.3f) }
        val farDist = vm.uiState.value.editorCamera.distance
        assertTrue(farDist > 45f && farDist <= 120f)

        // Invalid factors ignored
        vm.zoomActiveCamera(Float.NaN)
        vm.zoomActiveCamera(-2f)
        assertEquals(farDist, vm.uiState.value.editorCamera.distance, 1e-4f)

        // Zoom back in smoothly past old 1.2f limit
        repeat(30) { vm.zoomActiveCamera(0.75f) }
        val nearDist = vm.uiState.value.editorCamera.distance
        assertTrue(nearDist >= 0.35f && nearDist < 1.2f)
        assertTrue(nearDist < initialDist)
    }

    @Test
    fun `floating scene camera can be selected moved freely and rotated with fixed eye`() {
        val vm = StudioViewModel()
        val startRig = vm.uiState.value.sceneCamera
        val startEye = CameraMath.computeEye(startRig)

        // Ray aimed directly at the floating scene camera eye
        val origin = startEye + Vec3(0f, 0f, 5f)
        val ray = com.example.engine.Ray(origin, Vec3(0f, 0f, -1f))
        vm.handleViewportTap(ray)
        assertTrue(vm.uiState.value.sceneCameraSelected)
        assertTrue(vm.uiState.value.selectedIds.isEmpty())

        // Rotate in place preserves eye world position
        val rotated = CameraMath.rigWithFixedEye(
            eye = startEye,
            azimuthDeg = startRig.azimuthDeg + 35f,
            elevationDeg = startRig.elevationDeg - 10f,
            rollDeg = 0f,
            base = startRig
        )
        val rotatedEye = CameraMath.computeEye(rotated)
        assertEquals(startEye.x, rotatedEye.x, 1e-3f)
        assertEquals(startEye.y, rotatedEye.y, 1e-3f)
        assertEquals(startEye.z, rotatedEye.z, 1e-3f)
    }
}
