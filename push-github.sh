#!/system/bin/sh
# ============================================================
# PUSH FOREXLAB PARA O GITHUB
# Uso: sh push-github.sh
# ============================================================

cd /data/data/com.termux/files/home/projects/ForexLab

echo "=== Configurando Git ==="
git config user.name "elmermoraise17-alt"
git config user.email "elmermoraise17-alt@users.noreply.github.com"

echo ""
echo "=================================================================="
echo "  COLE SEU TOKEN DO GITHUB ABAIXO:"
echo "  (nao sera exibido na tela por seguranca)"
echo ""
echo "  Criar token: https://github.com/settings/tokens"
echo "  Escopo: repo"
echo "=================================================================="
echo ""

read -s TOKEN
echo ""

if [ -z "$TOKEN" ]; then
    echo "ERRO: Nenhum token fornecido."
    exit 1
fi

echo "=== Removendo remote antigo ==="
git remote remove origin 2>/dev/null

echo "=== Adicionando remote ==="
git remote add origin "https://elmermoraise17-alt:${TOKEN}@github.com/elmermoraise17-alt/Forex-Lab.git"

echo "=== Renomeando branch para main ==="
git branch -M main

echo "=== Enviando codigo para o GitHub ==="
git push -u origin main

echo ""
echo "=== CONCLUIDO ==="
echo "Acesse: https://github.com/elmermoraise17-alt/Forex-Lab"
echo "Build: https://github.com/elmermoraise17-alt/Forex-Lab/actions"
