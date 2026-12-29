Project Tip

In case of lesser chances of concurrent transactions making changes to the same data
(Lost Updates)
- Use Optimistic Locking instead of Pessimistic locking
- Internally neither JPA nor DB applies any locks
- Only at time of update , JPA checks the version (number or TimeStamp)
- in case of mismatched version 
 - Spring Supplied Tx manager bean throws Spring specific 
  OptimisticLockingFailureException

How to add this?
Simply add a field in Entity (either in BaseEntity or any specific) with annotation
Eg.
@Version //JPA annotation
private int | Integer entityVersion;


Lost updated is auto detected 
- Handle this exception in global exception handler
 - SC 409 (conflict) - send error message to the front end






Refer - https://vladmihalcea.com/optimistic-locking-version-property-jpa-hibernate/
https://thorben-janssen.com/ultimate-guide-association-mappings-jpa-hibernate/
Java Techie you tube channel
Java Brains 






