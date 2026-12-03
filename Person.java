package info;

public class Person {
 private int ID;
 private String name;
 private String phoneNumber;
 private  IBST<ITimeSlot, IRide> schedule;
 
 
 
 public Person(int iD, String name, String phoneNumber) {

	this.ID = iD;
	this.name = name;
	this.phoneNumber = phoneNumber;
	this.schedule = new BST<ITimeSlot,IRide>();
}
public int  getId() {
	 return ID;
 }
 public String getName() {
	 return name;
 }
 public String getPhoneNumber() {
	 return phoneNumber;
 }
 public IBST<ITimeSlot,IRide> getSchedule(){
	 return schedule;
 }
 public void setPhoneNumber(String phoneNumber) {
     if (phoneNumber == null || phoneNumber.length() != 10) {
         throw new IllegalArgumentException("Phone number must be of length 10");
     }
     for (int i = 0; i < phoneNumber.length(); i++) {
         if (phoneNumber.charAt(i) < '0' || phoneNumber.charAt(i) > '9') {
             throw new IllegalArgumentException("Phone number must be all numbers");
         }
     }
     this.phoneNumber = phoneNumber;
 }
@Override
 public String toString() {
	return "Person [ID=" + ID + ", name=" + name + ", phoneNumber=" + phoneNumber + "]";
}
 
}
