package com.mycompany.tailoringmanagement;
import java.math.BigDecimal;
public final class Money {
 private Money() {}
 public static BigDecimal parse(String input) {
  String s=input.trim().replaceFirst("(?i)\\s*RWF$", "").trim();
  if(!s.matches("(?:[0-9]+|[0-9]{1,3}(?:,[0-9]{3})+)(?:\\.[0-9]{1,2})?")) throw new IllegalArgumentException("Enter a valid amount, e.g. 15000 or 15,000 RWF.");
  return new BigDecimal(s.replace(",", ""));
 }
 public static void main(String[] args) { for(String s:new String[]{"15000","15,000 RWF","15000.00"}) if(parse(s).compareTo(new BigDecimal("15000"))!=0)throw new AssertionError(s); for(String s:new String[]{"1,5","-1","abc","1.234"}){try{parse(s);throw new AssertionError(s);}catch(IllegalArgumentException expected){}} System.out.println("Money tests passed"); }
}
