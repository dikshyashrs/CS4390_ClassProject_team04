# Makefile for CS4390 Project 
# Usage:
#   make          -- compile all source files
#   make run      -- compile then launch server + 3 clients
#   make clean    -- remove compiled class files
#   - Requires: javac, java
 
PORT    = 5012 
BIN 	= bin
SOURCES = TCPServer.java TCPClient.java TCPClientHandler.java \
          Calculator.java Message.java Parser.java ProtocolHelper.java
CLIENT1 = User1
CLIENT2 = User2
CLIENT3 = User3
 
# Default make
all: compile
 
# Compiles, used in run
compile:
	@echo "Compiling sources into $(BIN)."
	mkdir -p $(BIN)
	javac -d $(BIN) $(SOURCES)
	@echo "Compilation successful."
 
# Run (server + 3 clients with one math operation each into exit)
run: compile
	@echo "Starting server."
	java -cp $(BIN) TCPServer $(PORT) > server.log 2>&1 &
	sleep 2
	@echo "Starting clients..."
	printf "(10-3)*2\n5*50\n-3*3\nEXIT\n" | java -cp $(BIN) TCPClient $(PORT) localhost $(CLIENT1) > client1.log 2>&1 &
#	sleep 1
	printf "3-5\n55+20/(30-2)\nEXIT\n" | java -cp $(BIN) TCPClient $(PORT) localhost $(CLIENT2) > client2.log 2>&1 &
#	sleep 1
	printf "1.3 + 2.5\nEXIT\n" | java -cp $(BIN) TCPClient $(PORT) localhost $(CLIENT3) > client3.log 2>&1 &
	@echo "Check logs:"
	@echo "  cat connections.log"
	@echo "  cat server.log"
	@echo "  cat client[1-3].log"
 
# Make clean
clean:
	@echo "Removing compiled files."
	rm -rf $(BIN)
	@echo "Clean complete."
 
.PHONY: all compile run clean
