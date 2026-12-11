package com.neonrush.android;
import android.os.Bundle;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.neonrush.game.NeonRushGame;
public class AndroidLauncher extends AndroidApplication {
 @Override protected void onCreate(Bundle state) {
  super.onCreate(state);
  AndroidApplicationConfiguration config=new AndroidApplicationConfiguration();
  config.useImmersiveMode=true; config.useAccelerometer=false; config.useCompass=false;
  initialize(new NeonRushGame(),config);
 }
}
