# message-broker

This project is a simple message broker implemented in vanilla Java with MongoDB integration. 
Publishers send messages to named queues, and consumers subscribe to queues to process them reliably. 
Messages are first persisted in MongoDB to ensure durability and prevent loss, and consumers acknowledge messages after processing, 
at which point the messages are removed from the database. By saving messages before sending, 
the system avoids race conditions, ensuring that multiple consumers do not process the same message simultaneously.
