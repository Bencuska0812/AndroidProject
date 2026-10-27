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

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;

public class LoginFragment extends Fragment {

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        EditText emailField = view.findViewById(R.id.editEmail);
        EditText passwordField = view.findViewById(R.id.editPassword);

        view.findViewById(R.id.tvRegister).setOnClickListener(v ->
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new RegisterFragment())
                        .addToBackStack(null)
                        .commit()
        );

        view.findViewById(R.id.tvForgotPassword).setOnClickListener(v -> {
            String email = emailField.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                Toast.makeText(requireContext(),
                        "Először írd be az e-mail-címedet!",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(requireContext(),
                        "Ellenőrizd az e-mail-cím formátumát!",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseAuth.getInstance()
                    .sendPasswordResetEmail(email)
                    .addOnCompleteListener(requireActivity(), task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(requireContext(),
                                    "Ha tartozik fiók ehhez a címhez, elküldtük a visszaállító e-mailt.",
                                    Toast.LENGTH_LONG).show();
                        } else if (task.getException() instanceof FirebaseNetworkException) {
                            Toast.makeText(requireContext(),
                                    "Nincs internetkapcsolat.",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(requireContext(),
                                    "Nem sikerült elküldeni az e-mailt. Próbáld újra később.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });

        view.findViewById(R.id.btnLogin).setOnClickListener(v -> {
            String email = emailField.getText().toString().trim();
            String password = passwordField.getText().toString();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(requireContext(),
                        "Add meg az e-mail-címet és a jelszót!",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(requireContext(),
                        "Az e-mail-cím formátuma nem megfelelő.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseAuth.getInstance()
                    .signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(requireActivity(), task -> {
                        if (task.isSuccessful()) {
                            ((MainActivity) requireActivity()).showMainApp();
                        } else if (task.getException() instanceof FirebaseNetworkException) {
                            Toast.makeText(requireContext(),
                                    "Nincs internetkapcsolat.",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(requireContext(),
                                    "Sikertelen belépés. Ellenőrizd az e-mail-címet és a jelszót.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });

        return view;
    }
}