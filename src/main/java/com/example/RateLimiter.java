package com.example;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimiter {

  private static int MAX_REQUESTS = 3;
  private static long WINDOW = 30000;

  ConcurrentHashMap<String, Deque<Long>> requestMap = new ConcurrentHashMap<>();

  public void acceptRequest() {

    Scanner scanner = new Scanner(System.in);

    while (true) {

      System.out.print("Enter the user Id: ");
      String userId = scanner.nextLine();

      if (userId.equals("stop")) {
        System.out.println("Exiting the loop");
        break;
      }

      System.out.println(allowRequest(userId));
    }

    scanner.close();
  }

  private boolean allowRequest(String userId) {
    Deque<Long> qDeque = requestMap.computeIfAbsent(userId, val -> new ArrayDeque<>());

    synchronized (qDeque) {

      long currTime = System.currentTimeMillis();

      while (!qDeque.isEmpty() && (currTime - qDeque.peekFirst() > WINDOW)) {
        qDeque.removeFirst();
      }

      boolean requestAllowed = qDeque.size() < MAX_REQUESTS;

      if (requestAllowed) {
        qDeque.addLast(currTime);
        return true;
      }
    }
    return false;
  }

}
