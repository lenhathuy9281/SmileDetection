package com.lenhathuy.smiledetection

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.lenhathuy.smiledetection.databinding.FragmentLoginBinding
import com.lenhathuy.smiledetection.face.FaceStore

class LoginFormFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        FaceStore.faceAvatar?.let { bmp ->
            binding.backgroundImage.setImageBitmap(bmp)
            binding.avatarImage.setImageBitmap(bmp)
        }

        binding.signInButton.setOnClickListener {

        }

        binding.laterButton.setOnClickListener {

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}