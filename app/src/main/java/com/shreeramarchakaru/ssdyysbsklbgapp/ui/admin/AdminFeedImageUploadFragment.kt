package com.shreeramarchakaru.ssdyysbsklbgapp.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
import com.shreeramarchakaru.ssdyysbsklbgapp.BaseFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.HeaderTypes
import com.shreeramarchakaru.ssdyysbsklbgapp.data.drive.GoogleDriveCredentialProvider
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AuthRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.FragmentAdminFeedImageUploadBinding
import kotlinx.coroutines.launch

class AdminFeedImageUploadFragment : BaseFragment() {

    private var _binding: FragmentAdminFeedImageUploadBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AdminFeedImageUploadViewModel by viewModels()
    private val driveCredential by lazy {
        GoogleDriveCredentialProvider(requireContext().applicationContext)
    }

    private val pickImage = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            viewModel.onImageSelected(uri)
        }
    }

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            viewModel.onGoogleSignInSuccess(account)
        } catch (e: ApiException) {
            viewModel.onGoogleSignInCancelled()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminFeedImageUploadBinding.inflate(inflater, container, false)
        mListener?.onFragmentInteraction(
            HeaderTypes.ARROWTITLE,
            getString(R.string.manage_feed_image_upload),
            ""
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.etRoleId.setText(AuthRepository.DEFAULT_ROLE_ID)
        binding.etListIndex.setText("0")

        binding.btnPickImage.setOnClickListener {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.btnUpload.setOnClickListener {
            val uri = viewModel.selectedImageUri.value
            if (uri == null) {
                Toast.makeText(requireContext(), R.string.feed_no_image_selected, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val roleId = binding.etRoleId.text?.toString()?.trim().orEmpty()
            val index = binding.etListIndex.text?.toString()?.trim()?.toIntOrNull() ?: 0
            val summary = binding.etSummary.text?.toString().orEmpty()
            if (roleId.isEmpty()) {
                Toast.makeText(requireContext(), R.string.feed_role_id_required, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.uploadAndSaveToFirebase(uri, summary, roleId, index)
        }

        viewModel.selectedImageUri.observe(viewLifecycleOwner) { uri ->
            binding.tvSelectedImage.text = if (uri != null) {
                getString(R.string.feed_image_selected)
            } else {
                getString(R.string.feed_no_image_selected)
            }
        }
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressUpload.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnUpload.isEnabled = !loading
            binding.btnPickImage.isEnabled = !loading
        }
        viewModel.uploadedUrl.observe(viewLifecycleOwner) { url ->
            if (!url.isNullOrBlank()) {
                binding.tvResultUrl.visibility = View.VISIBLE
                binding.tvResultUrl.text = getString(R.string.feed_upload_success, url)
                binding.tvError.visibility = View.GONE
                Toast.makeText(requireContext(), R.string.admin_saved, Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                binding.tvError.visibility = View.VISIBLE
                binding.tvError.text = message
            } else {
                binding.tvError.visibility = View.GONE
            }
        }
        viewModel.requestGoogleSignIn.observe(viewLifecycleOwner) { request ->
            if (request == true) {
                googleSignInLauncher.launch(driveCredential.signInClient().signInIntent)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}