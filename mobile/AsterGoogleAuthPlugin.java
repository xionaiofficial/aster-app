package aster.app;

import android.os.CancellationSignal;
import androidx.core.content.ContextCompat;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;
import com.getcapacitor.*;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;

@CapacitorPlugin(name = "AsterGoogle")
public class AsterGoogleAuthPlugin extends Plugin {
  @PluginMethod
  public void signIn(PluginCall call) {
    String clientId = call.getString("clientId");
    if (clientId == null) { call.reject("missing_client_id"); return; }
    GetCredentialRequest request = new GetCredentialRequest.Builder()
      .addCredentialOption(new GetSignInWithGoogleOption.Builder(clientId).build())
      .build();
    CredentialManager.create(getContext()).getCredentialAsync(
      getActivity(), request, new CancellationSignal(), ContextCompat.getMainExecutor(getContext()),
      new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
        @Override
        public void onResult(GetCredentialResponse response) {
          Credential c = response.getCredential();
          if (!(c instanceof CustomCredential)
              || !GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(c.getType())) {
            call.reject("unexpected_credential");
            return;
          }
          JSObject out = new JSObject();
          out.put("idToken", GoogleIdTokenCredential.createFrom(((CustomCredential) c).getData()).getIdToken());
          call.resolve(out);
        }
        @Override
        public void onError(GetCredentialException e) {
          call.reject(e instanceof GetCredentialCancellationException ? "cancelled" : String.valueOf(e.getMessage()));
        }
      });
  }
}
