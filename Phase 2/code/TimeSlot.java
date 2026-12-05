public class TimeSlot implements ITimeSlot{
  IDateTime start;
  IDateTime end;
  public TimeSlot(IDateTime start, IDateTime end) {
      if (start == null || end == null)
          throw new IllegalArgumentException("Start and end must not be null.");
      if (start.compareTo(end) >= 0)
          throw new IllegalArgumentException("Start must be before end.");
      this.start = start;
      this.end = end;
  }
  public IDateTime getStart() {
	  return start;
  }
  public IDateTime getEnd() {
	  return end;
  }
  public int compareTo(ITimeSlot other) {
	  if (end.compareTo(other.getStart()) <= 0)
          return -1;
      if (start.compareTo(other.getEnd()) >= 0)
          return 1;
      return 0;
  }
  
  public String toString() {
      return "[" + start + " - " + end + ")";
  }

}
