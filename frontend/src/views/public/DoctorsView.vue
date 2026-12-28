<template>
  <PublicLayout>
    <!-- Hero Banner sáng chuyển sắc giống Hồng Ngọc, ServicesView & SpecialtiesView -->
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
            Đội ngũ bác sĩ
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
            <span class="font-medium text-[#0f5c54]">Bác sĩ</span>
          </nav>
          <p class="mt-4 max-w-lg text-sm leading-6 text-slate-600">
            Tìm bác sĩ theo tên hoặc chuyên khoa, xem lịch trống theo từng ngày
            và đặt lịch khám trực tuyến nhanh chóng.
          </p>
        </div>

        <!-- Ảnh thật bên phải Hero Banner -->
        <div class="hidden justify-end md:flex">
          <div
            class="relative h-48 w-full max-w-lg overflow-hidden rounded-2xl shadow-lg"
          >
            <img
              src="https://images.unsplash.com/photo-1582750433449-648ed127bb54?auto=format&fit=crop&w=1000&q=80"
              alt="Đội ngũ bác sĩ MedBook"
              class="h-full w-full object-cover object-center"
            />
            <div
              class="absolute inset-0 bg-gradient-to-r from-[#f2f8f7]/40 via-transparent to-transparent"
            ></div>
          </div>
        </div>
      </div>
    </section>

    <!-- Nội dung chính: 2 cột Sidebar trái + Danh sách thẻ DoctorCard phải -->
    <section
      ref="filterForm"
      class="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8"
    >
      <div class="grid gap-8 lg:grid-cols-[270px_1fr]">
        <!-- Cột trái: Tìm kiếm + Menu lọc chuyên khoa dọc -->
        <aside class="space-y-5">
          <form class="relative" @submit.prevent="reload">
            <input
              id="doctor-keyword"
              v-model="filters.keyword"
              type="text"
              placeholder="Tên bác sĩ hoặc chuyên khoa..."
              class="w-full rounded-lg border border-slate-200 bg-white py-2.5 pl-4 pr-10 text-sm text-slate-800 shadow-sm outline-none transition placeholder:text-slate-400 focus:border-[#0f5c54] focus:ring-2 focus:ring-[#0f5c54]/15"
            />
            <button
              type="submit"
              aria-label="Tìm bác sĩ"
              class="absolute right-2.5 top-1/2 -translate-y-1/2 rounded p-1 text-slate-400 transition hover:text-[#0f5c54]"
            >
              <i
                class="fa-solid fa-magnifying-glass text-sm"
                aria-hidden="true"
              ></i>
            </button>
          </form>

          <div
            class="overflow-hidden rounded-lg border border-slate-200 bg-white shadow-sm"
          >
            <button
              type="button"
              class="flex w-full items-center justify-between border-b border-slate-100 px-4 py-3 text-left text-sm transition"
              :class="
                filters.specialtyId === ''
                  ? 'bg-[#0f5c54] font-semibold text-white'
                  : 'text-slate-700 hover:bg-emerald-50/70 hover:text-[#0f5c54]'
              "
              @click="selectSpecialty('')"
            >
              <span class="truncate pr-2">Tất cả chuyên khoa</span>
              <span
                class="inline-flex min-w-[28px] items-center justify-center rounded px-1.5 py-0.5 text-xs font-semibold"
                :class="
                  filters.specialtyId === ''
                    ? 'bg-white/20 text-white'
                    : 'bg-slate-100 text-slate-600'
                "
              >
                {{ doctors.length }}
              </span>
            </button>

            <button
              v-for="opt in specialtyOptions"
              :key="opt.value"
              type="button"
              class="flex w-full items-center justify-between border-b border-slate-100 px-4 py-3 text-left text-sm transition last:border-b-0"
              :class="
                filters.specialtyId === opt.value
                  ? 'bg-[#0f5c54] font-semibold text-white'
                  : 'text-slate-700 hover:bg-emerald-50/70 hover:text-[#0f5c54]'
              "
              @click="selectSpecialty(opt.value)"
            >
              <span class="truncate pr-2">{{ opt.label }}</span>
              <i
                v-if="filters.specialtyId === opt.value"
                class="fa-solid fa-check text-xs text-white/90"
                aria-hidden="true"
              ></i>
            </button>
          </div>
        </aside>

        <!-- Cột phải: Danh sách bác sĩ + lịch khám -->
        <div>
          <p
            v-if="error"
            class="mb-6 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
            role="alert"
          >
            {{ error }}
          </p>

          <div v-else-if="loading" data-test="doctors-skeleton">
            <p class="sr-only" role="status">Đang tải danh sách bác sĩ…</p>
            <ul class="space-y-4" aria-hidden="true">
              <li
                v-for="n in 3"
                :key="n"
                class="grid gap-5 rounded-xl border border-slate-200 bg-white p-5 shadow-sm md:grid-cols-2"
              >
                <div class="flex gap-4">
                  <span
                    class="h-20 w-20 shrink-0 animate-pulse rounded-full bg-slate-200"
                  ></span>
                  <Skeleton
                    class="flex-1 pt-2"
                    :lines="4"
                    :widths="['55%', '35%', '90%', '75%']"
                  />
                </div>
                <div class="space-y-3 md:border-l md:border-slate-200 md:pl-5">
                  <div class="flex gap-2">
                    <span
                      v-for="d in 5"
                      :key="d"
                      class="h-12 w-16 animate-pulse rounded-md bg-slate-200"
                    ></span>
                  </div>
                  <div class="flex flex-wrap gap-2">
                    <span
                      v-for="s in 6"
                      :key="s"
                      class="h-9 w-28 animate-pulse rounded bg-slate-200"
                    ></span>
                  </div>
                </div>
              </li>
            </ul>
          </div>

          <EmptyState
            v-else-if="!doctors.length"
            class="rounded-xl border border-dashed border-slate-300 bg-white py-12"
            illustration="search"
            title="Chưa có bác sĩ phù hợp"
            message='Thử bỏ bớt từ khóa hoặc chọn "Tất cả chuyên khoa" rồi tìm lại.'
          />

          <ul v-else class="space-y-4" aria-label="Danh sách bác sĩ">
            <li
              v-for="(doctor, index) in doctors"
              :key="doctor.id"
              v-reveal="index"
              class="overflow-hidden rounded-xl border border-slate-200/90 bg-white shadow-sm transition hover:border-[#0f5c54]/40 hover:shadow-md"
            >
              <DoctorCard :doctor="doctor" />
            </li>
          </ul>

          <Pagination
            class="mt-6"
            :page="page"
            :total-pages="totalPages"
            @update:page="changePage"
          />
        </div>
      </div>
    </section>
  </PublicLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import { useRoute } from "vue-router";
import { EmptyState, Pagination, Skeleton } from "@/components/ui";
import DoctorCard from "@/components/booking/DoctorCard.vue";
import { reveal as vReveal, prefersReducedMotion } from "@/utils/motion";
import PublicLayout from "@/layouts/PublicLayout.vue";
import { catalogApi } from "@/api/catalog";
import { doctorsApi } from "@/api/doctors";
import { usePagination } from "@/composables/usePagination";
import { apiErrorMessage } from "@/utils/apiErrorMessage";
import { cleanParams } from "@/utils/params";

const route = useRoute();
const queryText = (value) =>
  String((Array.isArray(value) ? value[0] : value) ?? "").trim();
const initialSpecialtyId = queryText(route.query.specialtyId);

const filters = reactive({
  keyword: queryText(route.query.keyword).slice(0, 100),
  specialtyId: /^\d+$/.test(initialSpecialtyId) ? initialSpecialtyId : "",
});
const doctors = ref([]);
const specialtyOptions = ref([]);
const loading = ref(false);
const error = ref("");
const PAGE_SIZE = 8;
const filterForm = ref(null);
const { page, size, totalPages, setPageResponse, reset } = usePagination({
  size: PAGE_SIZE,
});

async function loadDoctors() {
  loading.value = true;
  error.value = "";
  try {
    const response = await doctorsApi.list(
      cleanParams({ ...filters, page: page.value, size: size.value }),
    );
    doctors.value = response?.content ?? [];
    setPageResponse(response);
  } catch (err) {
    doctors.value = [];
    error.value = apiErrorMessage(err);
  } finally {
    loading.value = false;
  }
}

function reload() {
  reset();
  return loadDoctors();
}

function selectSpecialty(id) {
  filters.specialtyId = id;
  reload();
}

function changePage(next) {
  page.value = next;
  loadDoctors();
  filterForm.value?.scrollIntoView?.({
    behavior: prefersReducedMotion() ? "auto" : "smooth",
    block: "start",
  });
}

onMounted(async () => {
  loadDoctors();
  try {
    const response = await catalogApi.specialties.list({ size: 100 });
    specialtyOptions.value = (response?.content ?? []).map((item) => ({
      label: item.name,
      value: String(item.id),
    }));
  } catch {
    specialtyOptions.value = [];
  }
});
</script>
