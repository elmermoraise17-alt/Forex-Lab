#!/system/bin/sh
# ============================================================
# SCRIPT DE PUSH PARA O GITHUB - FOREXLAB
# Uso: sh push-com-token.sh SEU_TOKEN_AQUI
# ============================================================

TOKEN="$1"

if [ -z "$TOKEN" ]; then
    echo "ERRO: Voce precisa fornecer o token como argumento."
    echo ""
    echo "Uso: sh push-com-token.sh SEU_TOKEN_AQUI"
    echo ""
    echo "Como criar o token:"
    echo "  1. Acesse: https://github.com/settings/tokens"
    echo "  2. Generate new token (classic)"
    echo "  3. Nome: forexlab-push"
    echo "  4. Marque apenas: repo"
    echo "  5. Copie o token gerado"
    echo ""
    echo "Exemplo:"
    echo "  sh push-com-token.sh ghp_abc123def456..."
    exit 1
fi

cd /data/data/com.termux/files/home/projects/ForexLab

echo "=== Configurando Git ==="
git config user.name "elmermoraise17-alt"
git config user.email "elmermoraise17-alt@users.noreply.github.com"
git config credential.helper store

echo "=== Configurando remote com token ==="
git remote remove origin 2>/dev/null
git remote add origin "https://elmermoraise17-alt:${TOKEN}@github.com/elmermoraise17-alt/Forex-Lab.git"

echo "=== Renomeando branch para main ==="
git branch -M main

echo "=== Enviando codigo para o GitHub ==="
git push -u origin main

echo ""
echo "=== Concluido! ==="
echo "Acesse: https://github.com/elmermoraise17-alt/Forex-Lab"
echo "Acompanhe o build em: https://github.com/elmermoraise17-alt/Forex-Lab/actions"
