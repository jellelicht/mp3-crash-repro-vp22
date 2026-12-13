import com.android.apksig.ApkSigner;
import com.android.apksig.ApkVerifier;
import java.io.File;
import java.io.FileInputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import java.util.List;

// usage: java -cp apksig.jar Sign.java <keystore.p12> <password> <alias> <in.apk> <out.apk>
public class Sign {
	public static void main(String[] a) throws Exception {
		char[] pw = a[1].toCharArray();
		KeyStore ks = KeyStore.getInstance("PKCS12");
		try (FileInputStream in = new FileInputStream(a[0])) { ks.load(in, pw); }
		PrivateKey key = (PrivateKey) ks.getKey(a[2], pw);
		X509Certificate cert = (X509Certificate) ks.getCertificate(a[2]);

		ApkSigner.SignerConfig cfg = new ApkSigner.SignerConfig.Builder("local", key, List.of(cert)).build();
		new ApkSigner.Builder(List.of(cfg))
				.setInputApk(new File(a[3]))
				.setOutputApk(new File(a[4]))
				.setMinSdkVersion(21)
				.setV1SigningEnabled(true)
				.setV2SigningEnabled(true)
				.setV3SigningEnabled(true)
				.build()
				.sign();

		ApkVerifier.Result r = new ApkVerifier.Builder(new File(a[4])).build().verify();
		System.out.println("verified=" + r.isVerified() + " v1=" + r.isVerifiedUsingV1Scheme()
				+ " v2=" + r.isVerifiedUsingV2Scheme() + " v3=" + r.isVerifiedUsingV3Scheme());
		r.getErrors().forEach(e -> System.out.println("ERR " + e));
	}
}
