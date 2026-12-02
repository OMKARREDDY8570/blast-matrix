package com.omkarreddy.blastmatrix;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.speech.tts.TextToSpeech;
import java.util.Locale;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.JavascriptInterface;
import android.view.Window;
import android.view.WindowManager;
import android.graphics.Color;
import android.content.Context;
import com.android.billingclient.api.*;
import java.util.*;

public class MainActivity extends Activity {
    private WebView web;
    private BillingClient billing;
    private final Map<String, ProductDetails> products = new HashMap<>();
    private boolean billingReady = false;
    private TextToSpeech tts;
    private boolean ttsReady = false;

    public class BlastBridge {
        @JavascriptInterface public void vibrate(int millis, int amplitude) {
            runOnUiThread(() -> {
                try {
                    Vibrator v=(Vibrator)getSystemService(Context.VIBRATOR_SERVICE);
                    if(v==null || !v.hasVibrator()) return;
                    int d=Math.max(8,Math.min(180,millis)), a=Math.max(1,Math.min(255,amplitude));
                    if(Build.VERSION.SDK_INT>=26) v.vibrate(VibrationEffect.createOneShot(d,a));
                    else v.vibrate(d);
                } catch(Exception ignored) {}
            });
        }
        @JavascriptInterface public void speak(String phrase) {
            runOnUiThread(() -> { try { if (ttsReady && tts != null && phrase != null && !phrase.trim().isEmpty()) { String safe=phrase.length()>90?phrase.substring(0,90):phrase; tts.speak(safe,TextToSpeech.QUEUE_FLUSH,null,"blast_voice_"+System.currentTimeMillis()); } } catch(Exception ignored) {} });
        }
        @JavascriptInterface public void buyProduct(String productId) {
            runOnUiThread(() -> launchPurchase(productId));
        }
        @JavascriptInterface public boolean billingAvailable() { return billingReady; }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        getWindow().setStatusBarColor(Color.rgb(7, 8, 20));
        getWindow().setNavigationBarColor(Color.rgb(7, 8, 20));
        getWindow().getDecorView().setSystemUiVisibility(0);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        tts = new TextToSpeech(this, status -> { if(status==TextToSpeech.SUCCESS){ int lang=tts.setLanguage(Locale.US); tts.setSpeechRate(0.96f); tts.setPitch(1.06f); ttsReady=lang!=TextToSpeech.LANG_MISSING_DATA&&lang!=TextToSpeech.LANG_NOT_SUPPORTED; } });
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(7, 8, 20));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setSupportZoom(false);
        web.addJavascriptInterface(new BlastBridge(), "BlastNative");
        web.setWebChromeClient(new WebChromeClient());
        setContentView(web);
        setupBilling();
        if (state == null) web.loadUrl("file:///android_asset/index.html");
        else web.restoreState(state);
    }

    private void setupBilling() {
        billing = BillingClient.newBuilder(this)
            .setListener((result, purchases) -> {
                if(result.getResponseCode()==BillingClient.BillingResponseCode.OK && purchases!=null) {
                    for(Purchase p:purchases) handlePurchase(p);
                } else if(result.getResponseCode()!=BillingClient.BillingResponseCode.USER_CANCELED) {
                    js("window.storeBillingResult && window.storeBillingResult(false,'Purchase unavailable. Try again later.')");
                }
            })
            .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
            .build();
        billing.startConnection(new BillingClientStateListener() {
            @Override public void onBillingSetupFinished(BillingResult result) {
                billingReady=result.getResponseCode()==BillingClient.BillingResponseCode.OK;
                if(billingReady) queryProducts();
                js("window.storeBillingReady && window.storeBillingReady("+billingReady+")");
            }
            @Override public void onBillingServiceDisconnected(){billingReady=false;}
        });
    }
    private void queryProducts() {
        List<QueryProductDetailsParams.Product> list=new ArrayList<>();
        for(String id:new String[]{"bm_gem_pack_small","bm_gem_pack_large","bm_vip_crystal"}) list.add(QueryProductDetailsParams.Product.newBuilder().setProductId(id).setProductType(BillingClient.ProductType.INAPP).build());
        QueryProductDetailsParams params=QueryProductDetailsParams.newBuilder().setProductList(list).build();
        billing.queryProductDetailsAsync(params,(result,query)->{
            if(result.getResponseCode()==BillingClient.BillingResponseCode.OK && query!=null)
                for(ProductDetails p:query) products.put(p.getProductId(),p);
        });
    }
    private void launchPurchase(String id) {
        if(!billingReady || !products.containsKey(id)) { js("window.storeBillingResult && window.storeBillingResult(false,'Google Play product is not configured yet.')"); return; }
        ProductDetails p=products.get(id);
        BillingFlowParams.ProductDetailsParams item=BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(p).build();
        BillingFlowParams params=BillingFlowParams.newBuilder().setProductDetailsParamsList(Collections.singletonList(item)).build();
        billing.launchBillingFlow(this,params);
    }
    private void handlePurchase(Purchase p) {
        if(p.getPurchaseState()!=Purchase.PurchaseState.PURCHASED) return;
        if(!p.isAcknowledged()) {
            AcknowledgePurchaseParams ack=AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.getPurchaseToken()).build();
            billing.acknowledgePurchase(ack,r->{ if(r.getResponseCode()==BillingClient.BillingResponseCode.OK) grant(p); });
        } else grant(p);
    }
    private void grant(Purchase p) {
        for(String id:p.getProducts()) {
            if(id.equals("bm_gem_pack_small")) js("window.storeGrant && window.storeGrant(120)");
            else if(id.equals("bm_gem_pack_large")) js("window.storeGrant && window.storeGrant(650)");
            else if(id.equals("bm_vip_crystal")) js("window.storeGrant && window.storeGrant(1500)");
        }
    }
    private void js(String code) { runOnUiThread(()->{if(web!=null) web.evaluateJavascript(code,null);}); }
    @Override protected void onSaveInstanceState(Bundle out) { web.saveState(out); super.onSaveInstanceState(out); }
    @Override public void onBackPressed() { web.evaluateJavascript("window.gameBack && window.gameBack()", null); }
    @Override protected void onDestroy() { if(billing!=null) billing.endConnection(); if(web!=null) web.destroy(); if(tts!=null){tts.stop();tts.shutdown();} super.onDestroy(); }
}