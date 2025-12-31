# Online Chat Application

## Overview
This is a simple Java-based chat application consisting of a Server and a Client. 
It uses Socket programming to allow multiple users to broadcast messages to one another.

## Files
1. ChatServer.java - The server that manages user connections and message broadcasting.
2. ChatClient.java - The client that connects to the server and provides the UI.

## How to Compile
Open your terminal or command prompt in the directory containing the files and run:
> javac ChatServer.java ChatClient.java

## How to Run
1. Start the Server first:
   > java ChatServer

2. Open a NEW terminal window (or multiple) for each client and run:
   > java ChatClient

## Implementation Details
- The Server uses a `CopyOnWriteArrayList` to manage active client threads safely.
- Unique User IDs are assigned via a static counter on the Server.
- The Client uses a separate thread (`ServerListener`) to read incoming messages asynchronously, allowing the user to type and receive messages simultaneously.