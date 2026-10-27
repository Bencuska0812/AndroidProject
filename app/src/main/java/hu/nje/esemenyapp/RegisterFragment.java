package hu.nje.esemenyapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class RegisterFragment extends Fragment {

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_register, container, false);

        EditText usernameField = view.findViewById(R.id.registerUsername);
        EditText emailField = view.findViewById(R.id.registerEmail);
        EditText passwordField = view.findViewById(R.id.registerPassword);
        EditText confirmPasswordField =
                view.findViewById(R.id.registerPasswordConfirm);

        view.findViewById(R.id.tvLogin).setOnClickListener(v ->
                getParentFragmentManager().popBackStack()
        );

        view.findViewById(R.id.btnRegister).setOnClickListener(v -> {
            String username = usernameField.getText().toString().trim();
            String email = emailField.getText().toString().trim();
            String password = passwordField.getText().toString();
            String confirmPassword = confirmPasswordField.getText().toString();

            if (TextUtils.isEmpty(username)
                    || TextUtils.isEmpty(email)
                    || TextUtils.isEmpty(password)
                    || TextUtils.isEmpty(confirmPassword)) {
                Toast.makeText(requireContext(),
                        "Tölts ki minden mezőt!",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(requireContext(),
                        "Az e-mail-cím formátuma nem megfelelő.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                Toast.makeText(requireContext(),
                        "A két jelszó nem egyezik!",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(requireContext(),
                        "A jelszó legalább 6 karakter legyen!",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseAuth auth = FirebaseAuth.getInstance();

            auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(requireActivity(), task -> {
                        if (!task.isSuccessful()) {
                            Toast.makeText(requireContext(),
                                    "Nem sikerült a regisztráció. Lehet, hogy ez az e-mail-cím már használatban van.",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        FirebaseUser user = auth.getCurrentUser();

                        if (user == null) {
                            Toast.makeText(requireContext(),
                                    "A fiók létrejött, de nem sikerült betölteni.",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        UserProfileChangeRequest profileUpdates =
                                new UserProfileChangeRequest.Builder()
                                        .setDisplayName(username)
                                        .build();

                        user.updateProfile(profileUpdates)
                                .addOnCompleteListener(requireActivity(), profileTask -> {
                                    if (profileTask.isSuccessful()) {
                                        Toast.makeText(requireContext(),
                                                "Sikeres regisztráció!",
                                                Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(requireContext(),
                                                "A fiók létrejött, de a felhasználónevet nem sikerült elmenteni.",
                                                Toast.LENGTH_LONG).show();
                                    }

                                    ((MainActivity) requireActivity()).showMainApp();
                                });
                    });
        });

        return view;
    }
}