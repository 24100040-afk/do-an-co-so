<template>
  <PublicLayout>
    <!-- Hero Banner sáng chuyển sắc giống Hồng Ngọc & ServicesView -->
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
            Chuyên khoa khám bệnh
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
            <span class="font-medium text-[#0f5c54]">Chuyên khoa</span>
          </nav>
          <p class="mt-4 max-w-lg text-sm leading-6 text-slate-600">
            Đội ngũ bác sĩ giàu kinh nghiệm cùng trang thiết bị hiện đại, đáp
            ứng toàn diện nhu cầu thăm khám và điều trị chuyên sâu.
          </p>
        </div>

        <!-- Ảnh thật bên phải Hero Banner -->
        <div class="hidden justify-end md:flex">
          <div
            class="relative h-48 w-full max-w-lg overflow-hidden rounded-2xl shadow-lg"
          >
            <img
              src="https://images.unsplash.com/photo-1519494026892-80bbd2d6fd0d?auto=format&fit=crop&w=1000&q=80"
              alt="Hệ thống chuyên khoa MedBook"
              class="h-full w-full object-cover"
            />
            <div
              class="absolute inset-0 bg-gradient-to-r from-[#f2f8f7]/40 via-transparent to-transparent"
            ></div>
          </div>
        </div>
      </div>
    </section>

    <!-- Nội dung chính: Sidebar trái + Grid 3 cột phải -->
    <section class="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div class="grid gap-8 lg:grid-cols-[270px_1fr]">
        <!-- Cột trái: Tìm kiếm + Menu lọc nhanh theo nhóm chuyên khoa -->
        <aside class="space-y-5">
          <div class="relative">
            <input
              v-model="keyword"
              type="search"
              placeholder="Tìm chuyên khoa..."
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
              v-for="cat in filterGroups"
              :key="cat.key"
              type="button"
              class="flex w-full items-center justify-between border-b border-slate-100 px-4 py-3 text-left text-sm transition last:border-b-0"
              :class="
                selectedGroup === cat.key
                  ? 'bg-[#0f5c54] font-semibold text-white'
                  : 'text-slate-700 hover:bg-emerald-50/70 hover:text-[#0f5c54]'
              "
              @click="selectedGroup = cat.key"
            >
              <span class="truncate pr-2">{{ cat.label }}</span>
              <span
                class="inline-flex min-w-[28px] items-center justify-center rounded px-1.5 py-0.5 text-xs font-semibold"
                :class="
                  selectedGroup === cat.key
                    ? 'bg-white/20 text-white'
                    : 'bg-slate-100 text-slate-600'
                "
              >
                {{ cat.count }}
              </span>
            </button>
          </div>
        </aside>

        <!-- Cột phải: Grid 3 cột thẻ chuyên khoa -->
        <div>
          <p
            v-if="error"
            class="mb-6 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
          >
            {{ error }}
          </p>

          <!-- Loading skeleton -->
          <div v-if="loading" class="grid gap-6 sm:grid-cols-2 xl:grid-cols-3">
            <div
              v-for="n in 6"
              :key="n"
              class="animate-pulse overflow-hidden rounded-xl border border-slate-200 bg-white"
            >
              <div class="h-40 bg-slate-200"></div>
              <div class="space-y-3 p-5">
                <div class="h-5 w-2/3 rounded bg-slate-200"></div>
                <div class="h-4 w-full rounded bg-slate-100"></div>
                <div class="h-4 w-4/5 rounded bg-slate-100"></div>
                <div class="mt-4 h-9 w-full rounded-lg bg-slate-100"></div>
              </div>
            </div>
          </div>

          <!-- Danh sách chuyên khoa -->
          <div
            v-else-if="filteredSpecialties.length"
            class="grid gap-6 sm:grid-cols-2 xl:grid-cols-3"
          >
            <article
              v-for="(item, idx) in filteredSpecialties"
              :key="item.id"
              class="group flex flex-col overflow-hidden rounded-xl border border-slate-200/90 bg-white shadow-sm transition duration-300 hover:-translate-y-1 hover:border-[#0f5c54]/40 hover:shadow-lg"
            >
              <!-- Ảnh đại diện chuyên khoa -->
              <div class="relative h-40 w-full overflow-hidden bg-slate-100">
                <img
                  :src="pickImage(item.name, idx)"
                  :alt="item.name"
                  class="h-full w-full object-cover transition duration-500 group-hover:scale-105"
                  loading="lazy"
                />
                <span
                  class="absolute right-3 top-3 rounded-full bg-white/95 px-2.5 py-1 text-xs font-semibold text-[#0f5c54] shadow-sm backdrop-blur"
                >
                  Đang hoạt động
                </span>
              </div>

              <!-- Nội dung thẻ -->
              <div class="flex flex-1 flex-col p-5">
                <div class="flex items-center gap-3">
                  <SpecialtyBadge :specialty="item" variant="icon" size="sm" />
                  <h2
                    class="line-clamp-1 text-base font-bold text-slate-900 transition group-hover:text-[#0f5c54]"
                  >
                    <RouterLink :to="`/specialties/${item.id}`">{{
                      item.name
                    }}</RouterLink>
                  </h2>
                </div>

                <p class="mt-3 line-clamp-3 text-sm leading-6 text-slate-500">
                  {{
                    item.description ||
                    "Chuyên khoa thăm khám và điều trị chuyên sâu trong hệ thống MedBook."
                  }}
                </p>

                <div
                  class="mt-auto flex items-center gap-2 border-t border-slate-100 pt-4"
                >
                  <RouterLink
                    :to="`/specialties/${item.id}`"
                    class="inline-flex flex-1 items-center justify-center rounded-full border border-slate-300 px-3 py-2 text-xs font-semibold text-slate-700 transition hover:border-[#0f5c54] hover:text-[#0f5c54]"
                  >
                    Xem chi tiết
                  </RouterLink>
                  <RouterLink
                    :to="`/patient/booking?specialtyId=${item.id}`"
                    class="inline-flex flex-1 items-center justify-center gap-1.5 rounded-full bg-[#0f5c54] px-3 py-2 text-xs font-semibold text-white transition hover:bg-[#0b4741]"
                  >
                    <i
                      class="fa-solid fa-calendar-plus text-[11px]"
                      aria-hidden="true"
                    ></i>
                    Đặt lịch
                  </RouterLink>
                </div>
              </div>
            </article>
          </div>

          <EmptyState
            v-else-if="!error"
            class="mt-2 rounded-xl border border-dashed border-slate-300 bg-white py-12"
            :title="
              keyword
                ? 'Không tìm thấy chuyên khoa phù hợp'
                : 'Chưa có chuyên khoa'
            "
          />
        </div>
      </div>
    </section>
  </PublicLayout>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import EmptyState from "@/components/ui/EmptyState.vue";
import SpecialtyBadge from "@/components/ui/SpecialtyBadge.vue";
import PublicLayout from "@/layouts/PublicLayout.vue";
import { catalogApi } from "@/api/catalog";
import { apiErrorMessage } from "@/utils/apiErrorMessage";

const specialties = ref([]);
const keyword = ref("");
const selectedGroup = ref("ALL");
const loading = ref(false);
const error = ref("");

const SPECIALTY_IMAGES = [
  "https://images.unsplash.com/photo-1584982751601-97dcc096659c?auto=format&fit=crop&w=800&q=80",
  "https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?auto=format&fit=crop&w=800&q=80",
  "https://images.unsplash.com/photo-1579684385127-1ef15d508118?auto=format&fit=crop&w=800&q=80",
  "https://images.unsplash.com/photo-1516549655169-df83a0774514?auto=format&fit=crop&w=800&q=80",
  "https://images.unsplash.com/photo-1588776814546-1ffcf47267a5?auto=format&fit=crop&w=800&q=80",
];

function pickImage(name = "", idx = 0) {
  const n = name.toLowerCase();
  if (n.includes("tim") || n.includes("mạch"))
    return "https://images.unsplash.com/photo-1576091160550-2173dba999ef?auto=format&fit=crop&w=800&q=80";
  if (n.includes("nội tổng quát") || n.includes("tổng quát"))
    return "https://images.unsplash.com/photo-1579684385127-1ef15d508118?auto=format&fit=crop&w=800&q=80";
  if (n.includes("răng") || n.includes("nha"))
    return "https://images.unsplash.com/photo-1588776814546-1ffcf47267a5?auto=format&fit=crop&w=800&q=80";
  if (n.includes("xét nghiệm") || n.includes("huyết"))
    return "https://images.unsplash.com/photo-1579154204601-01588f351e67?auto=format&fit=crop&w=800&q=80";
  if (
    n.includes("chẩn đoán") ||
    n.includes("hình ảnh") ||
    n.includes("siêu âm")
  )
    return "https://images.unsplash.com/photo-1516549655169-df83a0774514?auto=format&fit=crop&w=800&q=80";
  if (n.includes("ngoại") || n.includes("phẫu thuật"))
    return "https://images.unsplash.com/photo-1551076805-e1869033e561?auto=format&fit=crop&w=800&q=80";
  return SPECIALTY_IMAGES[idx % SPECIALTY_IMAGES.length];
}

function matchGroup(item, key) {
  const n = (item.name || "").toLowerCase();
  if (key === "ALL") return true;
  if (key === "NOI")
    return (
      n.includes("nội") ||
      n.includes("tim") ||
      n.includes("tiêu hóa") ||
      n.includes("hô hấp")
    );
  if (key === "NGOAI")
    return (
      n.includes("ngoại") ||
      n.includes("chấn thương") ||
      n.includes("phẫu thuật")
    );
  if (key === "NHI_SAN")
    return n.includes("nhi") || n.includes("sản") || n.includes("phụ khoa");
  if (key === "CAN_LAM_SANG")
    return (
      n.includes("xét nghiệm") ||
      n.includes("chẩn đoán") ||
      n.includes("hình ảnh") ||
      n.includes("siêu âm")
    );
  return true;
}

const filterGroups = computed(() => {
  const list = specialties.value;
  return [
    { key: "ALL", label: "Tất cả chuyên khoa", count: list.length },
    {
      key: "NOI",
      label: "Khối Nội khoa",
      count: list.filter((s) => matchGroup(s, "NOI")).length,
    },
    {
      key: "NGOAI",
      label: "Khối Ngoại khoa",
      count: list.filter((s) => matchGroup(s, "NGOAI")).length,
    },
    {
      key: "NHI_SAN",
      label: "Sản - Phụ & Nhi khoa",
      count: list.filter((s) => matchGroup(s, "NHI_SAN")).length,
    },
    {
      key: "CAN_LAM_SANG",
      label: "Cận lâm sàng",
      count: list.filter((s) => matchGroup(s, "CAN_LAM_SANG")).length,
    },
  ];
});

const filteredSpecialties = computed(() => {
  const q = keyword.value.trim().toLowerCase();
  return specialties.value.filter((item) => {
    const byGroup = matchGroup(item, selectedGroup.value);
    const byKey =
      !q ||
      item.name?.toLowerCase().includes(q) ||
      item.description?.toLowerCase().includes(q);
    return byGroup && byKey;
  });
});

onMounted(async () => {
  loading.value = true;
  try {
    const response = await catalogApi.specialties.list({ status: "ACTIVE" });
    specialties.value = Array.isArray(response?.content)
      ? response.content
      : response || [];
  } catch (err) {
    error.value = apiErrorMessage(err);
  } finally {
    loading.value = false;
  }
});
</script>
