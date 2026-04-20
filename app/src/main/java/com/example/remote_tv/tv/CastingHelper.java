package hs.duongminhthuymien.remotehub.tv;

import android.util.Log;

import hs.duongminhthuymien.remotehub.RemoteSession;

public class CastingHelper {

   public boolean castDemoMedia(RemoteSession session) {
      Log.d("CastingHelper", "castDemoMedia called");
      return session != null && session.isConnected();
   }
}