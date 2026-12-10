# Danilo Aura - Menu de Mods (Fabric 1.20.1)

## Como instalar no seu mod
1. Copie a pasta `src/main/java/com/danilo/aura/menu` inteira para o seu projeto
   (mesmo caminho em `src/main/java`).
2. Em `fabric.mod.json`, no bloco `"entrypoints"`, adicione na lista `client`:
   `"com.danilo.aura.menu.AuraMenu"`
   (se voce ja tem um ClientModInitializer, e so chamar `AuraMenu.init();` la dentro).
3. Faca commit e deixe o GitHub Actions gerar o .jar.
4. No jogo: **Right Shift** abre o menu.

Precisa do Fabric API (voce ja usa).

## Modulos
- Vida do Alvo: barra com numero da vida de quem voce mira
- Hitbox: linha grossa (slider de 1 a 10), cor e "ver pelas paredes"
- Aureola, Rastro, Brilhos: cosmeticos de particulas (so voce ve)

## Colocar o viewmodel no menu
Crie `ViewmodelModule extends Module`, ligue o `enabled` e os `Setting` aos valores
que o seu viewmodel ja usa, e descomente a linha em `Modules.java`.

## Fundo do menu com video e som
O menu toca quadros em loop + um .ogg com som. O botao "Som: ON/OFF" fica no topo do menu
(e o card "Fundo do Menu" liga/desliga o fundo todo, com volume e escurecimento na engrenagem).
Para trocar o video: `./converter_video.sh video.mp4 15 420` (precisa de ffmpeg) e faca commit
da pasta `src/main/resources/assets/danilo_aura`.
Sem os arquivos, o menu mostra so um fundo escuro e nao toca nada.
