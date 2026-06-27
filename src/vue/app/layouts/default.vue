<script setup>
const route = useRoute();
const appConfig = useAppConfig();
</script>

<template>
  <div
    class="shader-container w-full min-h-screen bg-[url('/index.webp')] bg-repeat bg-auto font-3270"
  >
    <div class="flex flex-col min-h-screen">
      <div
        class="navbar bg-base-100 shadow-sm border-b-2 border-primary gap-2 px-4"
      >
        <div class="flex flex-row flex-wrap">
          <div class="text-xl">
            <p>Unit ()</p>
          </div>
        </div>

        <div class="grow" />

        <div class="flex flex-row gap-4 h-full flex-none items-center">
          <a
            class="flex flex-row gap-2 items-center"
            href="https://github.com/AIBEST-26-Team-Aphrodite/unit"
            target="_blank"
          >
            <Icon size="32" name="pixelarticons:github-2" />
          </a>
        </div>
      </div>

      <AppBanners />
      <div class="flex flex-col flex-1 w-full">
        <slot />
      </div>
    </div>
  </div>
</template>
