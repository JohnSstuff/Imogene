GRADLE = ./gradlew
MAIN_CLASS = com.application.Application
BACKEND_CLASS = com.backend.BackendApplication
APP_PROJECT = app

# Build everything
all:
	$(GRADLE) build

# Run the main application (default project = app)
run:
	$(GRADLE) :$(APP_PROJECT):run -PmainClass=$(MAIN_CLASS)

#TODO: ADD New services here
# Clean all build outputs
clean:
	$(GRADLE) clean

test:
	$(Gradle) test
runServices:
	$(Gradle) bootRun