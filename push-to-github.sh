#!/system/bin/sh
# Script para enviar o ForexLab para o GitHub
# Execute: sh push-to-github.sh

cd /data/data/com.termux/files/home/projects/ForexLab

echo "=== Configurando Git ==="
git config user.name "elmermoraise17-alt"
git config user.email "elmermoraise17-alt@users.noreply.github.com"

echo "=== Configurando credential helper ==="
git config credential.helper store

echo "=== Adicionando repositório remoto (com usuario embutido) ==="
git remote remove origin 2>/dev/null
git remote add origin "https://elmermoraise17-alt@github.com/elmermoraise17-alt/Forex-Lab.git"

echo "=== Verificando remote ==="
git remote -v

echo "=== Renomeando branch para main ==="
git branch -M main

echo ""
echo "=================================================================="
echo "  AGORA VAI PEDIR SUA SENHA/TOKEN:"
echo "  - Usuario: ja esta preenchido (elmermoraise17-alt)"
echo "  - Senha: cole o seu Personal Access Token"
echo ""
echo "  Criar token em: https://github.com/settings/tokens"
echo "  Escopo necessario: repo"
echo "=================================================================="
echo ""

echo "=== Enviando código para o GitHub ==="
git push -u origin main

echo ""
echo "=== Concluido ==="
echo "Acesse: https://github.com/elmermoraise17-alt/Forex-Lab"
