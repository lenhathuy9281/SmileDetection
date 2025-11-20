package com.lenhathuy.smiledetection

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.lenhathuy.smiledetection.databinding.FragmentSmileDetectBinding
import com.lenhathuy.smiledetection.face.FaceStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

class SmileDetectFragment : Fragment() {

    private var _binding: FragmentSmileDetectBinding? = null
    private val binding get() = _binding!!

    private var isLoggedIn = false
    private var cameraProvider: ProcessCameraProvider? = null
    private var imageAnalysis: ImageAnalysis? = null
    private val cameraExecutor by lazy { Executors.newSingleThreadExecutor() }

    private val requestCameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                startCamera()
            } else {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.camera_permission_denied),
                    Toast.LENGTH_LONG
                ).show()

                binding.statusText.text = getString(R.string.no_camera_permission)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSmileDetectBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun allPermissionsGranted(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())

        cameraProviderFuture.addListener({
            val provider = cameraProviderFuture.get()
            cameraProvider = provider

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.previewView.surfaceProvider)
                }

            imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also { analysis ->
                    analysis.setAnalyzer(
                        cameraExecutor,
                        SmileAnalyzer (
                            onSmileDetected = { onSmileDetected() },
                            onDetectFailed = {}
                        )
                    )
                }

            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

            try {
                provider.unbindAll()
                provider.bindToLifecycle(
                    viewLifecycleOwner,
                    cameraSelector,
                    preview,
                    imageAnalysis
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }

        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun onSmileDetected() {
        if (isLoggedIn) return
        isLoggedIn = true

        val currentAvatar = binding.previewView.bitmap
        if (currentAvatar != null) {
            FaceStore.faceAvatar = currentAvatar
        }

        cameraProvider?.unbindAll()
        imageAnalysis = null
        cameraProvider = null

        viewLifecycleOwner.lifecycleScope.launch {
            binding.statusText.text = getString(R.string.smile_detected)

            Toast.makeText(
                requireContext(),
                getString(R.string.login_success),
                Toast.LENGTH_SHORT
            ).show()

            delay(1000)

            parentFragmentManager.beginTransaction().replace(
                (requireActivity() as MainActivity).findViewById<View>(R.id.fragmentContainer).id,
                LoginFormFragment()
            ).commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        imageAnalysis = null
        cameraProvider = null
        _binding = null
    }

    override fun onDestroy() {
        super.onDestroy()
        if (cameraExecutor != null) {
            cameraExecutor.shutdown()
        }
    }
}