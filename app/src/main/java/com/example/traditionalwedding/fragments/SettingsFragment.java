package com.example.traditionalwedding.fragments;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.traditionalwedding.databinding.FragmentSettingsBinding;
import com.example.traditionalwedding.network.ApiModels;
import com.example.traditionalwedding.network.WeddingRepository;
import com.example.traditionalwedding.utils.LocalDataStore;

import java.util.Locale;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private WeddingRepository repository;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = WeddingRepository.getInstance();
        setupActions();
        updateConnectionUi();
    }

    private void setupActions() {
        binding.btnBack.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
        binding.btnCopyCode.setOnClickListener(v -> copyOwnCode());
        binding.btnConnect.setOnClickListener(v -> connectCouple());
        binding.btnDisconnect.setOnClickListener(v -> disconnectCouple());
        binding.btnRegisterCode.setOnClickListener(v -> registerOwnCode());
    }

    private void copyOwnCode() {
        String ownCode = LocalDataStore.getOwnCoupleCode(requireContext());
        ClipboardManager clipboardManager = (ClipboardManager) requireContext()
                .getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboardManager != null) {
            clipboardManager.setPrimaryClip(ClipData.newPlainText("Mã kết nối bạn đời", ownCode));
        }
        Toast.makeText(requireContext(), "Đã sao chép mã " + ownCode, Toast.LENGTH_SHORT).show();
    }

    private void connectCouple() {
        String ownCode = LocalDataStore.getOwnCoupleCode(requireContext());
        String partnerCode = binding.edtPartnerCode.getText().toString()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (partnerCode.isEmpty()) {
            binding.tvCoupleStatus.setText("Vui lòng nhập mã của bạn đời.");
            return;
        }
        if (partnerCode.equals(ownCode)) {
            binding.tvCoupleStatus.setText("Mã của bạn đời phải khác mã của bạn.");
            return;
        }

        setLoading(true, "Đang gửi mã kết nối lên máy chủ...");
        repository.linkCouple(requireContext(), partnerCode, new WeddingRepository.RepositoryCallback<ApiModels.CoupleLinkResponse>() {
            @Override
            public void onSuccess(ApiModels.CoupleLinkResponse data) {
                if (!isFragmentReady()) {
                    return;
                }
                setLoading(false, "");
                if (data.isSuccess()) {
                    LocalDataStore.saveCoupleConnection(
                            requireContext(),
                            partnerCode,
                            data.partnerName,
                            data.sharedWeddingId
                    );
                    binding.edtPartnerCode.setText("");
                    updateConnectionUi();
                    Toast.makeText(requireContext(), "Kết nối bạn đời thành công", Toast.LENGTH_SHORT).show();
                } else {
                    binding.tvCoupleStatus.setText(data.getMessage().isEmpty()
                            ? "Mã bạn đời chưa hợp lệ hoặc đã hết hạn."
                            : data.getMessage());
                }
            }

            @Override
            public void onError(String message) {
                if (!isFragmentReady()) {
                    return;
                }
                setLoading(false, message);
            }
        });
    }

    private void disconnectCouple() {
        setLoading(true, "Đang hủy kết nối...");
        repository.disconnectCouple(requireContext(), new WeddingRepository.RepositoryCallback<ApiModels.SimpleResponse>() {
            @Override
            public void onSuccess(ApiModels.SimpleResponse data) {
                if (!isFragmentReady()) {
                    return;
                }
                LocalDataStore.clearCoupleConnection(requireContext());
                setLoading(false, "Đã hủy kết nối bạn đời.");
                updateConnectionUi();
            }

            @Override
            public void onError(String message) {
                if (!isFragmentReady()) {
                    return;
                }
                setLoading(false, message);
            }
        });
    }

    private void registerOwnCode() {
        setLoading(true, "Đang đăng ký mã với máy chủ...");
        repository.registerCoupleCode(requireContext(), new WeddingRepository.RepositoryCallback<ApiModels.CoupleCodeResponse>() {
            @Override
            public void onSuccess(ApiModels.CoupleCodeResponse data) {
                if (!isFragmentReady()) {
                    return;
                }
                setLoading(false, data.getMessage().isEmpty()
                        ? "Mã của bạn đã sẵn sàng để chia sẻ."
                        : data.getMessage());
            }

            @Override
            public void onError(String message) {
                if (!isFragmentReady()) {
                    return;
                }
                setLoading(false, message);
            }
        });
    }

    private void updateConnectionUi() {
        String ownCode = LocalDataStore.getOwnCoupleCode(requireContext());
        boolean connected = LocalDataStore.isCoupleConnected(requireContext());
        String partnerName = LocalDataStore.getPartnerName(requireContext());

        binding.tvOwnCode.setText("Mã của bạn: " + ownCode);
        binding.groupDisconnected.setVisibility(connected ? View.GONE : View.VISIBLE);
        binding.cardConnected.setVisibility(connected ? View.VISIBLE : View.GONE);
        binding.tvConnectedMessage.setText("Đã kết nối thành công với " + (partnerName.isEmpty() ? "Bạn đời" : partnerName));
        binding.tvCoupleStatus.setText(connected
                ? "Dữ liệu cưới hỏi sẽ được đồng bộ qua cùng một mã liên kết."
                : "Sẵn sàng kết nối với thiết bị của bạn đời.");
    }

    private void setLoading(boolean loading, String message) {
        binding.btnConnect.setEnabled(!loading);
        binding.btnDisconnect.setEnabled(!loading);
        binding.btnRegisterCode.setEnabled(!loading);
        if (!message.isEmpty()) {
            binding.tvCoupleStatus.setText(message);
            binding.tvSyncStatus.setText(message);
        }
    }

    private boolean isFragmentReady() {
        return isAdded() && binding != null;
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}
