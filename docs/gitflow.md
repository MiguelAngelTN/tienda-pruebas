# Flujo GitFlow – comandos usados

```bash
git init -b main
git add . && git commit -m "chore: proyecto base Maven con pruebas y pipelines"
git branch develop
git push -u origin main develop

# Funcionalidad
git switch -c feature/calculadora-descuento develop
git commit -am "feat: validación de descuento"
git push -u origin feature/calculadora-descuento
# -> Pull Request a develop (el CI debe pasar)

# Release
git switch -c release/1.0.0 develop
git switch main && git merge --no-ff release/1.0.0 && git tag -a v1.0.0 -m "Release 1.0.0"
git switch develop && git merge --no-ff release/1.0.0
git push origin main develop --tags
```
