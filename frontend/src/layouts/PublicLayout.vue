<template>
  <div class="flex min-h-screen flex-col bg-slate-50">
    <!-- Topbar phong cách Bệnh viện Quốc tế -->
    <header class="sticky top-0 z-40 bg-white shadow-sm">
      <div class="hidden bg-white md:block">
        <div
          class="mx-auto flex max-w-7xl items-stretch justify-between pl-4 sm:pl-6 lg:pl-8"
        >
          <!-- Khoảng trắng bên trái tạo góc vát chéo giống ảnh mẫu -->
          <div class="flex items-center py-2 text-xs text-slate-500">
            <span class="inline-flex items-center gap-1.5">
              <i
                class="fa-solid fa-location-dot text-[#0f5c54]"
                aria-hidden="true"
              ></i>
              Yên Nghĩa, Hà Đông, Hà Nội
            </span>
          </div>

          <!-- Dải xanh đậm vát chéo bên phải -->
          <div
            class="relative flex items-center gap-5 bg-[#0f5c54] px-6 py-2 text-xs text-white"
            style="
              clip-path: polygon(22px 0, 100% 0, 100% 100%, 0 100%);
              padding-left: 36px;
            "
          >
            <span class="inline-flex items-center gap-1.5">
              <i
                class="fa-solid fa-phone-volume text-emerald-200"
                aria-hidden="true"
              ></i>
              Hỗ trợ tư vấn
              <strong class="font-bold tracking-wide text-white"
                >024 7300 8866</strong
              >
            </span>
            <span class="h-3.5 w-px bg-white/25" aria-hidden="true"></span>
            <span class="inline-flex items-center gap-1.5">
              <i
                class="fa-solid fa-truck-medical text-emerald-200"
                aria-hidden="true"
              ></i>
              Cấp cứu
              <strong class="font-bold tracking-wide text-white"
                >1900 1234</strong
              >
            </span>

            <span class="h-3.5 w-px bg-white/25" aria-hidden="true"></span>

            <RouterLink
              v-if="canBook"
              to="/patient/booking"
              class="inline-flex items-center gap-1.5 rounded-full border border-white/60 bg-white/10 px-3 py-1 text-xs font-semibold text-white transition hover:bg-white hover:text-[#0f5c54]"
            >
              <i class="fa-solid fa-calendar-check" aria-hidden="true"></i>
              Đặt lịch khám
            </RouterLink>

            <div
              class="topbar-auth-links flex items-center gap-3 text-xs font-medium text-white"
            >
              <template v-if="!auth.isAuthenticated">
                <RouterLink
                  to="/register"
                  class="transition hover:text-emerald-200"
                  >Đăng ký</RouterLink
                >
                <span class="opacity-40">|</span>
                <RouterLink
                  to="/login"
                  class="font-semibold transition hover:text-emerald-200"
                  >Đăng nhập</RouterLink
                >
              </template>
              <template v-else>
                <UserMenu variant="public" />
              </template>
            </div>
          </div>
        </div>
      </div>

      <!-- Thanh Navigation chính màu trắng tinh -->
      <div class="border-b border-slate-200/80 bg-white">
        <div
          class="mx-auto flex max-w-7xl items-center justify-between gap-4 px-4 py-3 sm:px-6 lg:px-8"
        >
          <RouterLink
            to="/"
            class="flex shrink-0 items-center gap-2.5 text-xl font-extrabold tracking-tight text-slate-900"
          >
            <span
              class="inline-flex h-10 w-10 items-center justify-center rounded-xl bg-[#0f5c54] text-white shadow-sm"
            >
              <i class="fa-solid fa-heart-pulse text-lg" aria-hidden="true"></i>
            </span>
            <div class="leading-tight">
              <span>Med<span class="text-[#0f5c54]">Book</span></span>
              <span
                class="block text-[10px] font-semibold uppercase tracking-[0.18em] text-slate-400"
                >Hospital</span
              >
            </div>
          </RouterLink>

          <button
            class="rounded-md p-2 text-slate-700 hover:bg-slate-100 md:hidden"
            type="button"
            aria-label="Mở menu"
            @click="open = !open"
          >
            <i class="fa-solid fa-bars text-lg" aria-hidden="true"></i>
          </button>

          <nav class="hidden items-center gap-7 md:flex" aria-label="Chính">
            <RouterLink
              v-for="item in publicNav"
              :key="item.to"
              :to="item.to"
              class="relative py-2 text-[14px] font-medium text-slate-700 transition hover:text-[#0f5c54]"
              active-class="text-[#0f5c54] font-semibold after:absolute after:bottom-0 after:left-0 after:h-0.5 after:w-full after:rounded-full after:bg-[#0f5c54]"
            >
              {{ item.label }}
            </RouterLink>
          </nav>

          <!-- Nút tìm kiếm tròn giống ảnh mẫu -->
          <div class="hidden items-center gap-2.5 md:flex">
            <RouterLink
              to="/doctors"
              class="inline-flex h-9 w-9 items-center justify-center rounded-full border border-slate-200 bg-slate-50 text-slate-600 transition hover:border-[#0f5c54] hover:bg-[#0f5c54] hover:text-white"
              title="Tìm bác sĩ / chuyên khoa"
              aria-label="Tìm bác sĩ hoặc chuyên khoa"
            >
              <i
                class="fa-solid fa-magnifying-glass text-xs"
                aria-hidden="true"
              ></i>
            </RouterLink>
          </div>
        </div>
      </div>

      <!-- Menu Mobile -->
      <nav
        v-if="open"
        class="border-b border-slate-200 bg-white px-4 py-3 md:hidden"
        aria-label="Di động"
      >
        <RouterLink
          v-for="item in publicNav"
          :key="item.to"
          :to="item.to"
          class="block rounded-md px-3 py-2 text-sm font-medium text-slate-700 hover:bg-emerald-50 hover:text-[#0f5c54]"
          @click="open = false"
        >
          {{ item.label }}
        </RouterLink>
        <div class="mt-3 border-t border-slate-200 pt-3">
          <UserMenu variant="public" stacked @navigate="open = false" />
        </div>
      </nav>
    </header>

    <main class="flex-1">
      <slot />
    </main>

    <!-- Nút gọi nhanh nổi góc dưới màn hình -->
    <a
      href="tel:19001234"
      class="fixed bottom-6 left-6 z-30 inline-flex h-12 w-12 items-center justify-center rounded-full bg-rose-600 text-white shadow-lg shadow-rose-600/30 transition hover:scale-105 hover:bg-rose-700"
      title="Gọi hotline 1900 1234"
      aria-label="Gọi hotline 1900 1234"
    >
      <i class="fa-solid fa-phone-volume text-lg" aria-hidden="true"></i>
    </a>

    <RouterLink
      v-if="canBook"
      to="/patient/booking"
      class="fixed bottom-6 right-6 z-30 inline-flex h-12 w-12 items-center justify-center rounded-full bg-[#0f5c54] text-white shadow-lg shadow-[#0f5c54]/30 transition hover:scale-105 hover:bg-[#0b4741]"
      title="Đặt lịch khám nhanh"
      aria-label="Đặt lịch khám nhanh"
    >
      <i class="fa-solid fa-calendar-plus text-lg" aria-hidden="true"></i>
    </RouterLink>

    <!-- Footer chuẩn hóa -->
    <footer class="bg-[#0b2e2b] text-slate-300">
      <div class="mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8">
        <div class="grid gap-10 md:grid-cols-[1.5fr_1fr_1fr]">
          <div>
            <RouterLink
              to="/"
              class="inline-flex items-center gap-2.5 text-xl font-bold text-white"
            >
              <span
                class="inline-flex h-10 w-10 items-center justify-center rounded-xl bg-emerald-600 text-white"
              >
                <i class="fa-solid fa-heart-pulse" aria-hidden="true"></i>
              </span>
              MedBook
            </RouterLink>
            <p class="mt-4 max-w-sm text-sm leading-6 text-slate-300/90">
              Đặt lịch khám trực tuyến, theo dõi lịch hẹn, kết quả khám, đơn
              thuốc và tư vấn bác sĩ ở cùng một nơi.
            </p>
            <RouterLink
              v-if="canBook"
              to="/patient/booking"
              class="mt-6 inline-flex items-center rounded-full bg-emerald-600 px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-emerald-500"
              data-test="footer-booking"
            >
              <i class="fa-solid fa-calendar-plus mr-2" aria-hidden="true"></i
              >Đặt lịch khám
            </RouterLink>
          </div>

          <nav aria-labelledby="footer-explore">
            <h2
              id="footer-explore"
              class="text-sm font-semibold uppercase tracking-wide text-white"
            >
              Khám phá
            </h2>
            <ul class="mt-4 space-y-3 text-sm">
              <li v-for="item in publicNav" :key="item.to">
                <RouterLink
                  :to="item.to"
                  class="transition hover:text-white hover:underline"
                >
                  {{ item.label }}
                </RouterLink>
              </li>
            </ul>
          </nav>

          <nav aria-labelledby="footer-account">
            <h2
              id="footer-account"
              class="text-sm font-semibold uppercase tracking-wide text-white"
            >
              Tài khoản
            </h2>
            <ul class="mt-4 space-y-3 text-sm">
              <li v-for="item in accountNav" :key="item.to">
                <RouterLink
                  :to="item.to"
                  class="transition hover:text-white hover:underline"
                >
                  {{ item.label }}
                </RouterLink>
              </li>
            </ul>
          </nav>
        </div>

        <div
          class="mt-10 flex flex-col gap-3 border-t border-white/10 pt-6 text-sm text-slate-400 md:flex-row md:items-start md:justify-between md:gap-8"
        >
          <div>
            <p data-test="copyright">© {{ year }} {{ PROJECT.name }}</p>
            <p class="mt-1" data-test="project-info">
              Đề tài: {{ PROJECT.topic }} — {{ PROJECT.course }} ({{
                PROJECT.classSection
              }})
            </p>
          </div>
          <p class="md:shrink-0 md:text-right" data-test="data-notice">
            {{ PROJECT.dataNotice }}.
          </p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { computed, ref } from "vue";
import UserMenu from "@/components/auth/UserMenu.vue";
import { PROJECT } from "@/config/project";
import { useAuthStore } from "@/stores/auth";

const auth = useAuthStore();
const open = ref(false);
const year = new Date().getFullYear();
const publicNav = [
  { to: "/", label: "Trang chủ" },
  { to: "/specialties", label: "Chuyên khoa" },
  { to: "/doctors", label: "Bác sĩ" },
  { to: "/services", label: "Dịch vụ" },
  { to: "/reviews", label: "Đánh giá" },
  { to: "/about", label: "Giới thiệu" },
];

const canBook = computed(
  () => !auth.isAuthenticated || auth.hasRole("PATIENT"),
);
const accountNav = computed(() =>
  auth.isAuthenticated
    ? [
        { to: auth.dashboardPath, label: "Bảng điều khiển" },
        { to: "/account/profile", label: "Hồ sơ tài khoản" },
        { to: "/account/change-password", label: "Đổi mật khẩu" },
      ]
    : [
        { to: "/login", label: "Đăng nhập" },
        { to: "/register", label: "Đăng ký" },
        { to: "/forgot-password", label: "Quên mật khẩu" },
      ],
);
</script>
