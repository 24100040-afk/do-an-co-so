<template>
  <PublicLayout>
    <!-- Hero Banner sáng chuyển sắc giống Hồng Ngọc -->
    <section
      class="relative overflow-hidden border-b border-slate-200/80 bg-gradient-to-r from-white via-[#f2f8f7] to-[#dceee9]"
    >
      <div
        class="mx-auto grid max-w-7xl items-center gap-6 px-4 py-10 sm:px-6 md:grid-cols-[1.1fr_1fr] lg:px-8 lg:py-12"
      >
        <div class="relative z-10">
          <h1
            class="text-3xl font-extrabold tracking-tight text-slate-900 sm:text-4xl"
          >
            Danh sách dịch vụ
          </h1>
          <nav
            class="mt-3 flex items-center gap-2 text-sm text-slate-500"
            aria-label="Breadcrumb"
          >
            <RouterLink to="/" class="transition hover:text-[#0f5c54]"
              >Trang chủ</RouterLink
            >
            <i
              class="fa-solid fa-chevron-right text-[10px] text-slate-400"
              aria-hidden="true"
            ></i>
            <span class="font-medium text-[#0f5c54]">Dịch vụ</span>
          </nav>
          <p class="mt-4 max-w-lg text-sm leading-6 text-slate-600">
            Hệ thống dịch vụ khám chuyên khoa, tầm soát và xét nghiệm hiện đại
            với đội ngũ bác sĩ giàu kinh nghiệm.
          </p>
        </div>

        <!-- Ảnh thật bên phải Hero Banner -->
        <div class="hidden justify-end md:flex">
          <div
            class="relative h-48 w-full max-w-lg overflow-hidden rounded-2xl shadow-lg"
          >
            <img
              src="https://images.unsplash.com/photo-1579684385127-1ef15d508118?auto=format&fit=crop&w=1000&q=80"
              alt="Đội ngũ bác sĩ tư vấn bệnh nhân"
              class="h-full w-full object-cover"
            />
            <div
              class="absolute inset-0 bg-gradient-to-r from-[#f2f8f7]/40 via-transparent to-transparent"
            ></div>
          </div>
        </div>
      </div>
    </section>

    <!-- Nội dung chính: 2 cột Sidebar trái + Grid 3 cột ảnh thật phải -->
    <section class="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div class="grid gap-8 lg:grid-cols-[270px_1fr]">
        <!-- Cột trái: Tìm kiếm + Menu lọc dọc có badge số lượng -->
        <aside class="space-y-5">
          <div class="relative">
            <input
              v-model="keyword"
              type="text"
              placeholder="Tìm kiếm"
              class="w-full rounded-lg border border-slate-200 bg-white py-2.5 pl-4 pr-10 text-sm text-slate-800 shadow-sm outline-none transition placeholder:text-slate-400 focus:border-[#0f5c54] focus:ring-2 focus:ring-[#0f5c54]/15"
            />
            <i
              class="fa-solid fa-magnifying-glass pointer-events-none absolute right-3.5 top-1/2 -translate-y-1/2 text-sm text-slate-400"
              aria-hidden="true"
            ></i>
          </div>

          <div
            class="overflow-hidden rounded-lg border border-slate-200 bg-white shadow-sm"
          >
            <button
              v-for="cat in filterCategories"
              :key="cat.key"
              type="button"
              class="flex w-full items-center justify-between border-b border-slate-100 px-4 py-3 text-left text-sm transition last:border-b-0"
              :class="
                selectedCategory === cat.key
                  ? 'bg-[#0f5c54] font-semibold text-white'
                  : 'text-slate-700 hover:bg-emerald-50/70 hover:text-[#0f5c54]'
              "
              @click="
                selectedCategory = cat.key;
                visibleCount = 6;
              "
            >
              <span class="truncate pr-2">{{ cat.label }}</span>
              <span
                class="inline-flex min-w-[28px] items-center justify-center rounded px-1.5 py-0.5 text-xs font-semibold"
                :class="
                  selectedCategory === cat.key
                    ? 'bg-white/20 text-white'
                    : 'bg-slate-100 text-slate-600'
                "
              >
                {{ cat.count }}
              </span>
            </button>
          </div>
        </aside>

        <!-- Cột phải: Grid 3 cột thẻ dịch vụ có ảnh thật -->
        <div>
          <p
            v-if="error"
            class="mb-6 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
          >
            {{ error }}
          </p>

          <!-- Trạng thái đang tải -->
          <div v-if="loading" class="grid gap-6 sm:grid-cols-2 xl:grid-cols-3">
            <div
              v-for="i in 6"
              :key="i"
              class="animate-pulse overflow-hidden rounded-xl border border-slate-200 bg-white"
            >
              <div class="h-48 bg-slate-200"></div>
              <div class="space-y-3 p-4">
                <div class="h-4 w-3/4 rounded bg-slate-200"></div>
                <div class="h-3 w-full rounded bg-slate-200"></div>
              </div>
            </div>
          </div>

          <!-- Trạng thái rỗng -->
          <div
            v-else-if="filteredServices.length === 0"
            class="flex flex-col items-center justify-center rounded-xl border border-dashed border-slate-300 bg-white px-6 py-16 text-center"
          >
            <i
              class="fa-solid fa-stethoscope text-4xl text-slate-300"
              aria-hidden="true"
            ></i>
            <p class="mt-3 text-base font-semibold text-slate-700">
              Không tìm thấy dịch vụ phù hợp
            </p>
            <p class="mt-1 text-sm text-slate-500">
              Hãy thử đổi từ khóa hoặc chọn lại mục "Tất cả".
            </p>
          </div>

          <!-- Danh sách thẻ dịch vụ dạng Grid 3 cột -->
          <div v-else>
            <div class="grid gap-6 sm:grid-cols-2 xl:grid-cols-3">
              <article
                v-for="(item, idx) in displayedServices"
                :key="item.id || idx"
                class="group flex flex-col overflow-hidden rounded-xl border border-slate-200/90 bg-white shadow-sm transition duration-300 hover:-translate-y-1 hover:border-[#0f5c54]/40 hover:shadow-lg"
              >
                <!-- Ảnh thật 100% -->
                <div class="relative h-48 w-full overflow-hidden bg-slate-100">
                  <img
                    :src="pickImage(item.name, idx)"
                    :alt="item.name"
                    class="h-full w-full object-cover transition duration-500 group-hover:scale-105"
                    loading="lazy"
                  />
                  <span
                    class="absolute right-3 top-3 rounded-full bg-white/95 px-2.5 py-1 text-xs font-semibold text-[#0f5c54] shadow-sm backdrop-blur"
                  >
                    <i class="fa-regular fa-clock mr-1" aria-hidden="true"></i>
                    {{ item.durationMinutes || 30 }} phút
                  </span>
                </div>

                <!-- Nội dung thẻ -->
                <div class="flex flex-1 flex-col p-5">
                  <h2
                    class="line-clamp-2 text-base font-bold leading-snug text-slate-900 transition group-hover:text-[#0f5c54]"
                  >
                    {{ item.name }}
                  </h2>
                  <p class="mt-2 line-clamp-2 text-sm leading-6 text-slate-500">
                    {{
                      item.description ||
                      "Gồm các hạng mục khám lâm sàng, tư vấn chuyên khoa và theo dõi kết quả trên hệ thống."
                    }}
                  </p>

                  <div
                    class="mt-auto flex items-center justify-between border-t border-slate-100 pt-4"
                  >
                    <div>
                      <p
                        class="text-[11px] uppercase tracking-wide text-slate-400"
                      >
                        Chi phí
                      </p>
                      <p class="text-base font-extrabold text-[#0f5c54]">
                        {{ formatCurrency(item.price) }}
                      </p>
                    </div>
                    <RouterLink
                      to="/patient/booking"
                      class="inline-flex items-center gap-1.5 rounded-full bg-[#0f5c54] px-3.5 py-2 text-xs font-semibold text-white transition hover:bg-[#0b4741]"
                    >
                      Đặt lịch
                      <i
                        class="fa-solid fa-arrow-right text-[10px]"
                        aria-hidden="true"
                      ></i>
                    </RouterLink>
                  </div>
                </div>
              </article>
            </div>

            <!-- Nút Xem nhiều hơn giống Hồng Ngọc -->
            <div
              v-if="filteredServices.length > visibleCount"
              class="mt-10 flex justify-center"
            >
              <button
                type="button"
                class="rounded-full border border-slate-300 bg-white px-8 py-2.5 text-sm font-medium italic text-slate-700 transition hover:border-[#0f5c54] hover:text-[#0f5c54]"
                @click="visibleCount += 6"
              >
                Xem nhiều hơn
              </button>
            </div>
          </div>
        </div>
      </div>
    </section>
  </PublicLayout>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import PublicLayout from "@/layouts/PublicLayout.vue";
import { catalogApi } from "@/api/catalog";
import { apiErrorMessage } from "@/utils/apiErrorMessage";
import { formatCurrency } from "@/utils/formatters";

const services = ref([]);
const loading = ref(false);
const error = ref("");
const keyword = ref("");
const selectedCategory = ref("ALL");
const visibleCount = ref(6);

const MEDICAL_IMAGES = [
  "https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?auto=format&fit=crop&w=800&q=80",
  "https://images.unsplash.com/photo-1581594693702-fbdc51b2763b?auto=format&fit=crop&w=800&q=80",
  "https://images.unsplash.com/photo-1579684453423-f84349ef60b0?auto=format&fit=crop&w=800&q=80",
  "https://images.unsplash.com/photo-1551076805-e1869033e561?auto=format&fit=crop&w=800&q=80",
  "https://images.unsplash.com/photo-1584982751601-97dcc096659c?auto=format&fit=crop&w=800&q=80",
  "https://images.unsplash.com/photo-1588776814546-1ffcf47267a5?auto=format&fit=crop&w=800&q=80",
];

function pickImage(name = "", idx = 0) {
  const n = name.toLowerCase();
  if (n.includes("răng") || n.includes("nha"))
    return "https://images.unsplash.com/photo-1588776814546-1ffcf47267a5?auto=format&fit=crop&w=800&q=80";
  if (n.includes("xét nghiệm") || n.includes("máu") || n.includes("test"))
    return "https://images.unsplash.com/photo-1579154204601-01588f351e67?auto=format&fit=crop&w=800&q=80";
  if (
    n.includes("siêu âm") ||
    n.includes("x-quang") ||
    n.includes("nội soi") ||
    n.includes("ct")
  )
    return "https://images.unsplash.com/photo-1516549655169-df83a0774514?auto=format&fit=crop&w=800&q=80";
  if (n.includes("phẫu thuật") || n.includes("mổ"))
    return "https://images.unsplash.com/photo-1551076805-e1869033e561?auto=format&fit=crop&w=800&q=80";
  if (n.includes("tim") || n.includes("mạch"))
    return "https://images.unsplash.com/photo-1628348068343-c6a848d2b6dd?auto=format&fit=crop&w=800&q=80";
  return MEDICAL_IMAGES[idx % MEDICAL_IMAGES.length];
}

function matchCategory(service, key) {
  const name = (service.name || "").toLowerCase();
  const mins = Number(service.durationMinutes || 0);
  if (key === "ALL") return true;
  if (key === "GENERAL")
    return (
      name.includes("khám") ||
      name.includes("tư vấn") ||
      name.includes("tổng quát")
    );
  if (key === "TEST")
    return (
      name.includes("xét nghiệm") ||
      name.includes("máu") ||
      name.includes("test") ||
      name.includes("sinh hóa")
    );
  if (key === "IMAGING")
    return (
      name.includes("siêu âm") ||
      name.includes("x-quang") ||
      name.includes("ct") ||
      name.includes("mri") ||
      name.includes("nội soi")
    );
  if (key === "FAST") return mins > 0 && mins <= 30;
  if (key === "LONG") return mins > 30;
  return true;
}

const filterCategories = computed(() => {
  const list = services.value;
  return [
    { key: "ALL", label: "Tất cả", count: list.length },
    {
      key: "GENERAL",
      label: "Khám & Tư vấn chuyên khoa",
      count: list.filter((s) => matchCategory(s, "GENERAL")).length,
    },
    {
      key: "TEST",
      label: "Xét nghiệm & Tầm soát",
      count: list.filter((s) => matchCategory(s, "TEST")).length,
    },
    {
      key: "IMAGING",
      label: "Chẩn đoán hình ảnh",
      count: list.filter((s) => matchCategory(s, "IMAGING")).length,
    },
    {
      key: "FAST",
      label: "Dịch vụ nhanh (≤ 30 phút)",
      count: list.filter((s) => matchCategory(s, "FAST")).length,
    },
    {
      key: "LONG",
      label: "Chuyên sâu (> 30 phút)",
      count: list.filter((s) => matchCategory(s, "LONG")).length,
    },
  ];
});

const filteredServices = computed(() => {
  const q = keyword.value.trim().toLowerCase();
  return services.value.filter((item) => {
    const byCat = matchCategory(item, selectedCategory.value);
    const byKey =
      !q ||
      (item.name || "").toLowerCase().includes(q) ||
      (item.description || "").toLowerCase().includes(q);
    return byCat && byKey;
  });
});

const displayedServices = computed(() =>
  filteredServices.value.slice(0, visibleCount.value),
);

onMounted(async () => {
  loading.value = true;
  try {
    const response = await catalogApi.services.list({ status: "ACTIVE" });
    services.value = Array.isArray(response?.content)
      ? response.content
      : response || [];
  } catch (err) {
    error.value = apiErrorMessage(err);
  } finally {
    loading.value = false;
  }
});
</script>
