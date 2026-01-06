#!/bin/bash
# Interactive helper to diagnose and fix the "ContainerConfig" / missing-image error
# Usage: sudo bash scripts/repair_docker_compose.sh

set -euo pipefail

echo "== Repair helper for docker-compose 'ContainerConfig' / missing-image error"

which docker >/dev/null 2>&1 || { echo "docker not found in PATH" >&2; exit 1; }
which docker-compose >/dev/null 2>&1 || { echo "docker-compose not found in PATH" >&2; exit 1; }

pwd_now="$(pwd)"
backup_dir="$pwd_now/docker_backups"
mkdir -p "$backup_dir"

echo
echo "1) Estado actual de contenedores e imágenes"
sudo docker ps -a --format 'table {{.ID}}	{{.Names}}	{{.Status}}	{{.Image}}'

echo
echo "Listado completo de imágenes (IDs sin truncar):"
sudo docker images --no-trunc

read -r -p $'¿Quieres buscar específicamente el sha256 que aparecía en tu error (20ed13a0f3cd)? [y/N] ' ans
if [[ "$ans" =~ ^[Yy]$ ]]; then
  sudo docker images --no-trunc | grep 20ed13a0f3cd || echo "Imagen con ese sha no encontrada."
fi

echo
# Try to detect likely problematic container by name or old container ids
possible_containers=("task-management-app" "54f8c59f7302")
found_containers=()
for c in "${possible_containers[@]}"; do
  if sudo docker ps -a --format '{{.Names}}' | grep -xq "$c"; then
    found_containers+=("$c")
  else
    # check as id prefix
    if sudo docker ps -a --format '{{.ID}}' | grep -xq "$c"; then
      found_containers+=("$c")
    fi
  fi
done

if [ ${#found_containers[@]} -gt 0 ]; then
  echo
  echo "Contenedores detectados (nombres/ids comunes):"
  for c in "${found_containers[@]}"; do
    echo "- $c"
    sudo docker inspect "$c" || true
  done
else
  echo
  echo "No encontré automáticamente los contenedores comunes. Revisa la lista anterior y toma nota del CONTAINER ID o NAME problemático."
fi

echo
read -r -p $'¿Deseas crear un backup del volumen `postgres_data` ahora? (recomendado) [y/N] ' do_backup
if [[ "$do_backup" =~ ^[Yy]$ ]]; then
  timestamp=$(date +%Y%m%d%H%M%S)
  backup_file="$backup_dir/postgres_data_backup_$timestamp.tar.gz"
  echo "Creando backup del volumen 'postgres_data' en: $backup_file"
  sudo docker run --rm -v postgres_data:/data -v "$backup_dir":/backup alpine \
    sh -c "cd /data && tar czf /backup/$(basename $backup_file) ."
  echo "Backup completado: $backup_file"
  echo
else
  echo "Omitiendo backup (NO recomendado si no tienes otra copia)."
fi

# Ask for container to remove
echo
read -r -p $'Introduce el CONTAINER ID o NAME problemático para eliminar (ej: 54f8c59f7302 o task-management-app), o deja vacío para omitir: ' container_to_remove
if [ -n "$container_to_remove" ]; then
  echo "Inspeccionando $container_to_remove..."
  sudo docker inspect "$container_to_remove" || { echo "No se pudo inspeccionar $container_to_remove"; }
  echo
  read -r -p $'¿Eliminar el contenedor especificado ahora? Esto forzará la eliminación. [y/N] ' confirm_rm
  if [[ "$confirm_rm" =~ ^[Yy]$ ]]; then
    echo "Eliminando contenedor $container_to_remove"
    sudo docker rm -f "$container_to_remove" || echo "Fallo al eliminar $container_to_remove"
  else
    echo "Se omitió la eliminación del contenedor."
  fi
else
  echo "No se indicó contenedor para eliminar. Continuando..."
fi

# Offer to remove the specific image sha if present
read -r -p $'¿Deseas buscar y eliminar la imagen sha256:20ed13a0f3cd si existe? [y/N] ' remove_img
if [[ "$remove_img" =~ ^[Yy]$ ]]; then
  image_ids=( $(sudo docker images --no-trunc --format '{{.Repository}} {{.ID}}' | awk '/20ed13a0f3cd/ {print $2}') )
  if [ ${#image_ids[@]} -eq 0 ]; then
    echo "No se encontró una imagen con ese sha en `docker images`."
  else
    for img in "${image_ids[@]}"; do
      echo "Intentando eliminar imagen $img"
      sudo docker rmi "$img" || echo "Fallo al eliminar imagen $img (quizá usada por otro contenedor)"
    done
  fi
fi

# Prune unused dangling images (safe)
read -r -p $'¿Ejecutar `docker image prune -f` para limpiar imágenes dangling no usadas? [y/N] ' do_prune
if [[ "$do_prune" =~ ^[Yy]$ ]]; then
  sudo docker image prune -f
fi

# Restart docker daemon (optional)
read -r -p $'¿Reiniciar el servicio Docker ahora? Requiere sudo y puede afectar contenedores en ejecución. [y/N] ' do_restart
if [[ "$do_restart" =~ ^[Yy]$ ]]; then
  echo "Reiniciando Docker..."
  sudo systemctl restart docker
  echo "Docker reiniciado."
fi

# Recreate compose
echo
read -r -p $'¿Volver a levantar los servicios con `docker-compose up -d --build --force-recreate` ahora? [y/N] ' do_compose
if [[ "$do_compose" =~ ^[Yy]$ ]]; then
  echo "Ejecutando: sudo docker-compose up -d --build --force-recreate"
  sudo docker-compose up -d --build --force-recreate
  echo "docker-compose ha terminado. Comprueba con 'sudo docker ps' y 'sudo docker-compose logs -f' si hay fallos."
else
  echo "Se omitió la recreación de los servicios."
fi

echo
echo "== Script finalizado. Revisa el estado con:"
echo "  sudo docker ps -a"
echo "  sudo docker images --no-trunc"
echo "  sudo docker-compose logs -f"

exit 0
