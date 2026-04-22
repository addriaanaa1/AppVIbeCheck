package com.vibecheck.app.ui.vibes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.chip.Chip
import com.vibecheck.app.data.model.Place
import com.vibecheck.app.data.model.VibeType
import com.vibecheck.app.databinding.BottomSheetVibeBinding

class VibeBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetVibeBinding? = null
    private val binding get() = _binding!!
    private var selectedVibe: String? = null
    private var onSubmit: ((String, Int, String) -> Unit)? = null

    companion object {
        private const val ARG_PLACE_ID   = "place_id"
        private const val ARG_PLACE_NAME = "place_name"
        private const val ARG_PLACE_EMOJI = "place_emoji"

        fun newInstance(place: Place, onSubmit: (String, Int, String) -> Unit): VibeBottomSheet {
            return VibeBottomSheet().apply {
                arguments = Bundle().apply {
                    putString(ARG_PLACE_ID,    place.id)
                    putString(ARG_PLACE_NAME,  place.name)
                    putString(ARG_PLACE_EMOJI, place.emoji)
                }
                this.onSubmit = onSubmit
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetVibeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val placeName  = arguments?.getString(ARG_PLACE_NAME)  ?: ""
        val placeEmoji = arguments?.getString(ARG_PLACE_EMOJI) ?: "📍"

        binding.tvPlaceName.text = "$placeEmoji $placeName"

        // Crear chips de vibras dinámicamente
        VibeType.values().forEach { type ->
            val chip = Chip(requireContext()).apply {
                text = type.fullLabel
                isCheckable = true
                setOnCheckedChangeListener { _, checked ->
                    if (checked) selectedVibe = type.fullLabel
                }
            }
            binding.chipGroupVibes.addView(chip)
        }

        // Slider de intensidad
        binding.seekIntensity.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.tvIntensityValue.text = progress.toString()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        // Submit
        binding.btnSubmitVibe.setOnClickListener {
            val vibe = selectedVibe
            if (vibe == null) {
                binding.tvError.visibility = View.VISIBLE
                binding.tvError.text = "Elige una vibra 👆"
                return@setOnClickListener
            }
            binding.tvError.visibility = View.GONE
            val intensity = binding.seekIntensity.progress
            val message   = binding.etMessage.text.toString().trim()
            onSubmit?.invoke(vibe, intensity, message)
            dismiss()
        }

        binding.btnCancel.setOnClickListener { dismiss() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
