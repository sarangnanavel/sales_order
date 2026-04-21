package com.cov.orderbooking.Service;

public interface MessageInterface {

   public void  onMessage(String message);
   public void onFailed(String message);
}
