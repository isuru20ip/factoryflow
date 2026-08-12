# FactoryFlow UI - Docker Instructions

This document provides instructions on how to configure, run, update, and re-run the application using Docker.

## Prerequisites

- [Docker](https://docs.docker.com/get-docker/) installed on your machine.
- (Optional) Docker Compose if you prefer managing the container with it in the future.

## 1. Build the Docker Image

To package your application into a Docker image, open your terminal in the root of the project (where the `Dockerfile` is located) and run the following command:

```bash
docker build -t factoryflow-ui .
```

- `-t factoryflow-ui`: Tags the image with the name `factoryflow-ui`.
- `.`: Tells Docker to use the current directory for the build context.

## 2. Run the Application

Once the image is built, you can run it as a container:

```bash
docker run -d -p 8080:80 --name factoryflow-app factoryflow-ui
```

- `-d`: Runs the container in detached mode (in the background).
- `-p 8080:80`: Maps port 8080 on your host machine to port 80 inside the container (where Nginx is serving the app). You can change `8080` to any available port on your machine.
- `--name factoryflow-app`: Gives the running container a memorable name.
- `factoryflow-ui`: The name of the image you built in the previous step.

**Access the application:** Open your web browser and navigate to [http://localhost:8080](http://localhost:8080).

## 3. Configure the Application

Since this is a Vite (React/Vue) application, environment variables are typically injected at build time. 

If you need to change configurations based on the environment, create a `.env` file (e.g., `.env.production`) and rebuild the Docker image:

1. Create a `.env` file and add your variables (prefixed with `VITE_`):
   ```
   VITE_API_URL=https://api.yourdomain.com
   ```
2. Rebuild the image: `docker build -t factoryflow-ui .`
3. Restart the container (see instructions below).

*Note: For runtime configuration in a compiled frontend app, you would typically need to fetch a configuration JSON file on app load or inject variables into the `index.html` via a shell script before Nginx starts. The current setup uses build-time configuration.*

## 4. Stop the Application

If you need to stop the running container:

```bash
docker stop factoryflow-app
```

## 5. Update and Re-run the Application

When you make changes to the source code (e.g., editing files in the `src` folder), you will need to update the Docker image and re-run the container to see those changes.

Follow these steps:

1. **Rebuild the image:**
   ```bash
   docker build -t factoryflow-ui .
   ```

2. **Stop the existing container:**
   ```bash
   docker stop factoryflow-app
   ```

3. **Remove the old container:**
   ```bash
   docker rm factoryflow-app
   ```

4. **Run the new container:**
   ```bash
   docker run -d -p 8080:80 --name factoryflow-app factoryflow-ui
   ```

### Shortcut for Updating (One-liner)

You can chain the commands together to quickly update and restart the container:

```bash
docker build -t factoryflow-ui . && docker stop factoryflow-app && docker rm factoryflow-app && docker run -d -p 8080:80 --name factoryflow-app factoryflow-ui
```

## Troubleshooting

- **Check container logs:** If the application isn't running as expected, you can view the Nginx logs:
  ```bash
  docker logs factoryflow-app
  ```
- **Access the container shell:** To inspect files inside the running container:
  ```bash
  docker exec -it factoryflow-app /bin/sh
  ```
