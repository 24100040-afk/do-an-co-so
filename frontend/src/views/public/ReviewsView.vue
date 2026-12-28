<template>
  <PublicLayout>
    <!-- Hero Banner sáng chuyển sắc giống Hồng Ngọc, ServicesView, SpecialtiesView & DoctorsView -->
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
            Đánh giá khám chữa bệnh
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
            <span class="font-medium text-[#0f5c54]">Đánh giá</span>
          </nav>
          <p class="mt-4 max-w-lg text-sm leading-6 text-slate-600">
            Tổng hợp đánh giá thực tế từ người bệnh sau các lần khám đã hoàn
            thành tại hệ thống MedBook.
          </p>
        </div>

        <!-- Ảnh minh họa bên phải Hero Banner -->
        <div class="hidden justify-end md:flex">
          <div
            class="relative h-48 w-full max-w-lg overflow-hidden rounded-2xl shadow-lg"
          >
            <img
              src="https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?auto=format&fit=crop&w=1000&q=80"
              alt="Đánh giá khám chữa bệnh MedBook"
              class="h-full w-full object-cover object-center"
            />
            <div
              class="absolute inset-0 bg-gradient-to-r from-[#f2f8f7]/40 via-transparent to-transparent"
            ></div>
          </div>
        </div>
      </div>
    </section>

    <!-- Nội dung chính: 2 cột Sidebar trái + Danh sách đánh giá phải -->
    <section class="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div class="grid gap-8 lg:grid-cols-[270px_1fr]">
        <!-- Cột trái: Bộ lọc dọc -->
        <aside class="space-y-5">
          <div
            class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"
          >
            <h2
              class="mb-4 flex items-center gap-2 text-sm font-bold text-slate-900"
            >
              <i
                class="fa-solid fa-filter text-[#0f5c54]"
                aria-hidden="true"
              ></i>
              Bộ lọc đánh giá
            </h2>

            <form class="space-y-4" @submit.prevent="reload">
              <BaseSelect
                id="review-specialty"
                v-model="filters.specialtyId"
                label="Chuyên khoa"
                placeholder="Tất cả chuyên khoa"
                :options="specialtyOptions"
              />
              <BaseSelect
                id="review-doctor"
                v-model="filters.doctorId"
                label="Bác sĩ"
                placeholder="Tất cả bác sĩ"
                :options="doctorOptions"
              />
              <BaseSelect
                id="review-rating"
                v-model="filters.rating"
                label="Số sao"
                placeholder="Tất cả"
                :options="ratingOptions"
              />

              <button
                type="submit"
                :disabled="loading"
                class="inline-flex w-full items-center justify-center gap-2 rounded-full bg-[#0f5c54] px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-[#0b4741] disabled:cursor-not-allowed disabled:opacity-60"
              >
                <i
                  class="fa-solid fa-magnifying-glass text-xs"
                  aria-hidden="true"
                ></i>
                {{ loading ? "Đang lọc..." : "Áp dụng lọc" }}
              </button>
            </form>
          </div>

          <div
            class="rounded-xl border border-emerald-100 bg-emerald-50/60 p-4 text-xs leading-5 text-slate-600"
          >
            <p class="font-semibold text-[#0f5c54]">
              <i
                class="fa-solid fa-shield-halved mr-1.5"
                aria-hidden="true"
              ></i>
              Cam kết minh bạch
            </p>
            <p class="mt-1.5">
              Chỉ người bệnh đã hoàn thành lần khám mới gửi được đánh giá. Tên
              người đánh giá được rút gọn để bảo vệ thông tin cá nhân.
            </p>
          </div>
        </aside>

        <!-- Cột phải: Thống kê + Danh sách đánh giá -->
        <div>
          <div
            class="mb-5 flex flex-wrap items-center justify-between gap-3 rounded-xl border border-slate-200 bg-white px-5 py-3.5 shadow-sm"
          >
            <p class="text-sm text-slate-600" aria-live="polite">
              Hiển thị
              <strong class="font-bold text-[#0f5c54]">{{ total }}</strong>
              đánh giá phù hợp
            </p>
            <RouterLink
              to="/doctors"
              class="inline-flex items-center gap-1.5 text-xs font-semibold text-[#0f5c54] transition hover:underline"
            >
              Xem danh sách bác sĩ
              <i
                class="fa-solid fa-arrow-right text-[10px]"
                aria-hidden="true"
              ></i>
            </RouterLink>
          </div>

          <div
            class="rounded-xl border border-slate-200/90 bg-white p-5 shadow-sm"
          >
            <ReviewList
              :reviews="reviews"
              :loading="loading"
              :error="error"
              show-doctor
              empty-text="Chưa có đánh giá phù hợp"
            />
          </div>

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
import { BaseSelect, Pagination } from "@/components/ui";
import ReviewList from "@/components/reviews/ReviewList.vue";
import PublicLayout from "@/layouts/PublicLayout.vue";
import { catalogApi } from "@/api/catalog";
import { doctorsApi } from "@/api/doctors";
import { reviewsApi } from "@/api/reviews";
import { usePagination } from "@/composables/usePagination";
import { apiErrorMessage } from "@/utils/apiErrorMessage";
import { cleanParams } from "@/utils/params";

const route = useRoute();
const queryId = (value) => {
  const text = String((Array.isArray(value) ? value[0] : value) ?? "").trim();
  return /^\d+$/.test(text) ? text : "";
};

const filters = reactive({
  specialtyId: queryId(route.query.specialtyId),
  doctorId: queryId(route.query.doctorId),
  rating: "",
});
const ratingOptions = [5, 4, 3, 2, 1].map((stars) => ({
  label: `${stars} sao`,
  value: String(stars),
}));
const specialtyOptions = ref([]);
const doctorOptions = ref([]);
const reviews = ref([]);
const total = ref(0);
const loading = ref(false);
const error = ref("");
const { page, size, totalPages, setPageResponse, reset } = usePagination({
  size: 10,
});

async function loadReviews() {
  loading.value = true;
  error.value = "";
  try {
    const response = await reviewsApi.listPublic(
      cleanParams({ ...filters, page: page.value, size: size.value }),
    );
    reviews.value = response?.content ?? [];
    total.value = response?.totalElements ?? 0;
    setPageResponse(response);
  } catch (err) {
    reviews.value = [];
    error.value = apiErrorMessage(err);
  } finally {
    loading.value = false;
  }
}

function reload() {
  reset();
  return loadReviews();
}

function changePage(next) {
  page.value = next;
  loadReviews();
}

onMounted(async () => {
  loadReviews();
  const [specialties, doctors] = await Promise.all([
    catalogApi.specialties.list({ size: 100 }).catch(() => null),
    doctorsApi.list({ size: 100 }).catch(() => null),
  ]);
  specialtyOptions.value = (specialties?.content ?? []).map((item) => ({
    label: item.name,
    value: String(item.id),
  }));
  doctorOptions.value = (doctors?.content ?? []).map((item) => ({
    label: item.fullName,
    value: String(item.id),
  }));
});
</script>
