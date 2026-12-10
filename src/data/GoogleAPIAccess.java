package data;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.Collections;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.services.androidpublisher.AndroidPublisher;
//import com.google.api.services.androidpublisher.AndroidPublisher.Purchases.Products.Get;
import com.google.api.services.androidpublisher.model.ProductPurchase;


public class GoogleAPIAccess {
	public static  String CLIENT_ID =    "371017999734-6k0m5qnlp4bbic5jgfvc9fkrv7jc5fu9.apps.googleusercontent.com";
	public static  String CLIENT_EMAIL = "371017999734-6k0m5qnlp4bbic5jgfvc9fkrv7jc5fu9@developer.gserviceaccount.com";
	public static  String PACKAGE_NAME = "com.team.nltb"/*"com.cybercell.ninjaworld"*/;
	private static final HttpTransport HTTP_TRANSPORT = new NetHttpTransport();
	private static final JsonFactory JSON_FACTORY = new JacksonFactory();
	private static final String SCOPES = "https://www.googleapis.com/auth/androidpublisher";
//	private static final File P12_KEY = new File("76c989c0d53f60eb26d566e504144eec5cfcbcab-privatekey.p12");
	private static final File P12_KEY = new File("knight_online.p12");


	private static GoogleAPIAccess _instance = null;
	
	public static GoogleAPIAccess instance() {
		if (_instance == null) _instance = new GoogleAPIAccess();
		return _instance;
	}
	public boolean validatePurchase(String productId, String token) {
//		boolean result = false;
//		try {
//			final GoogleCredential credential = new GoogleCredential.Builder()
//				.setTransport(HTTP_TRANSPORT)
//				.setJsonFactory(JSON_FACTORY)
//				.setServiceAccountId(CLIENT_EMAIL)
//				.setServiceAccountScopes(Collections.singleton(SCOPES))
//				.setServiceAccountPrivateKeyFromP12File(P12_KEY)
//				.build();
//			final AndroidPublisher publisher = new AndroidPublisher.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential).setApplicationName("Knight Age")
//				.build();
//			
////			String accessToken = ""; // va cai nay cung ko can *3
//			try {
////				if (credential.refreshToken()) {
////					accessToken = credential.getAccessToken();
////					System.out.println(accessToken);
////				} // nen cung ko can cai nay luon *2
//				//Get g = publisher.inapppurchases().get(PACKAGE_NAME, "avatar_gold_10", "knijdjngfnlamibdocmbloga.AO-J1OzIarqbmtqEp2sIf3HCElJJD51BXaQ946V4yA63EYA-feRa7apabwGJxO0vSMCihAVxw2zmYN5sr8bRkylRhhKd4zumLkXA1m4T8Ynj-EyDj5wrlp7wWr_scION5zV9KEbW1zr2");
//				Get g = publisher.inapppurchases().get(PACKAGE_NAME, productId, token);
////				g.setOauthToken(accessToken); // ko can cai nay .... *1
//				InappPurchase purchase = g.execute();
////				System.out.println("PURCHASE: " + purchase.toPrettyString());
//				result = true;
//			} catch (Exception e) {
//				result = false;
//				e.printStackTrace();
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
		boolean result = false;
		try {
			final GoogleCredential credential = new GoogleCredential.Builder()
				.setTransport(HTTP_TRANSPORT)
				.setJsonFactory(JSON_FACTORY)
				.setServiceAccountId(CLIENT_EMAIL)
				.setServiceAccountScopes(Collections.singleton(SCOPES))
				.setServiceAccountPrivateKeyFromP12File(P12_KEY)
				.build();
//			System.out.println("xac thuc key");
			final AndroidPublisher publisher = new AndroidPublisher.Builder(HTTP_TRANSPORT, JSON_FACTORY, credential)
				.setApplicationName("Knight Age")
				.build();
			
			try {
				//Get g = publisher.inapppurchases().get(PACKAGE_NAME, "avatar_gold_10", "knijdjngfnlamibdocmbloga.AO-J1OzIarqbmtqEp2sIf3HCElJJD51BXaQ946V4yA63EYA-feRa7apabwGJxO0vSMCihAVxw2zmYN5sr8bRkylRhhKd4zumLkXA1m4T8Ynj-EyDj5wrlp7wWr_scION5zV9KEbW1zr2");
//				Get g=publisher.purchases().products().get(PACKAGE_NAME, productId, token);
//				ProductPurchase purchase = g.execute();
//				System.out.println("PURCHASE: " + purchase.toPrettyString());
//				result = true;
			} catch (Exception e) {
				result = false;
				e.printStackTrace();
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return result;
	}
	 /** Authorizes the installed application to access user's protected data. */
	 private Credential authorize() throws Exception {
	   // load client secrets
	   GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY,
	       new InputStreamReader(new FileInputStream("client_secrets")));
	   // set up authorization code flow
//	   GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
//	       HTTP_TRANSPORT, JSON_FACTORY, clientSecrets,
//	       Collections.singleton(CalendarScopes.CALENDAR)).setDataStoreFactory(dataStoreFactory)
//	      .build();
	   // authorize
	   return null;// new AuthorizationCodeInstalledApp(flow, new LocalServerReceiver()).authorize("user");
	}
}
