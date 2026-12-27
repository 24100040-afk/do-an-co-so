<template>
  <PublicLayout>
    <PageHeader
      title="Chuyên khoa khám bệnh"
      description="Đội ngũ bác sĩ giàu kinh nghiệm cùng trang thiết bị hiện đại, đáp ứng toàn diện nhu cầu thăm khám và điều trị."
    />

    <section class="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <!-- Thanh tìm kiếm & thống kê -->
      <div
        class="mb-8 flex flex-col gap-4 rounded-xl border border-slate-200 bg-white p-4 shadow-sm sm:flex-row sm:items-center sm:justify-between"
      >
        <div class="relative w-full sm:max-w-md">
          <i
            class="fa-solid fa-magnifying-glass pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 text-sm text-slate-400"
            aria-hidden="true"
          ></i>
          <input
            v-model="keyword"
            type="search"
            placeholder="Tìm chuyên khoa (ví dụ: Nội khoa, Nhi, Tim mạch...)"
            class="w-full rounded-lg border border-slate-300 py-2.5 pl-10 pr-4 text-sm text-slate-900 outline-none transition focus:border-primary-500 focus:ring-2 focus:ring-primary-100"
          />
        </div>
        <p v-if="!loading" class="text-sm text-slate-600">
          Hiển thị
          <strong class="font-semibold text-slate-950">{{
            filteredSpecialties.length
          }}</strong>
          chuyên khoa đang hoạt động
        </p>
      </div>

      <!-- Loading skeleton -->
      <div v-if="loading" class="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
        <div
          v-for="n in 6"
          :key="n"
          class="animate-pulse rounded-xl border border-slate-200 bg-white p-6"
        >
          <div class="h-11 w-11 rounded-lg bg-slate-200"></div>
          <div class="mt-4 h-5 w-2/3 rounded bg-slate-200"></div>
          <div class="mt-3 h-4 w-full rounded bg-slate-100"></div>
          <div class="mt-2 h-4 w-4/5 rounded bg-slate-100"></div>
          <div class="mt-6 h-9 w-full rounded-lg bg-slate-100"></div>
        </div>
      </div>

      <!-- Danh sách chuyên khoa -->
      <div
        v-else-if="filteredSpecialties.length"
        class="grid gap-6 sm:grid-cols-2 lg:grid-cols-3"
      >
        <article
          v-for="item in filteredSpecialties"
          :key="item.id"
          class="group flex flex-col justify-between rounded-xl border border-slate-200 bg-white p-6 shadow-sm transition hover:-translate-y-1 hover:border-primary-200 hover:shadow-md"
        >
          <div>
            <div class="flex items-start justify-between gap-3">
              <SpecialtyBadge :specialty="item" variant="icon" size="sm" />
              <span
                class="rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-700"
              >
                Đang hoạt động
              </span>
            </div>

            <h2
              class="mt-4 text-lg font-bold text-slate-950 transition group-hover:text-primary-700"
            >
              <RouterLink :to="`/specialties/${item.id}`">{{
                item.name
              }}</RouterLink>
            </h2>
            <p class="mt-2 line-clamp-3 text-sm leading-6 text-slate-600">
              {{
                item.description ||
                "Chuyên khoa thăm khám và điều trị chuyên sâu trong hệ thống MedBook."
              }}
            </p>
          </div>

          <div
            class="mt-6 flex items-center gap-2 border-t border-slate-100 pt-4"
          >
            <RouterLink
              :to="`/specialties/${item.id}`"
              class="inline-flex flex-1 items-center justify-center rounded-lg border border-slate-300 px-3 py-2 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
            >
              Xem chi tiết
            </RouterLink>
            <RouterLink
              :to="`/patient/booking?specialtyId=${item.id}`"
              class="inline-flex flex-1 items-center justify-center rounded-lg bg-primary-600 px-3 py-2 text-sm font-semibold text-white transition hover:bg-primary-700"
            >
              <i class="fa-solid fa-calendar-plus mr-1.5" aria-hidden="true"></i
              >Đặt lịch
            </RouterLink>
          </div>
        </article>
      </div>

      <EmptyState
        v-else-if="!error"
        class="mt-6"
        :title="
          keyword ? 'Không tìm thấy chuyên khoa phù hợp' : 'Chưa có chuyên khoa'
        "
      />
      <p
        v-if="error"
        class="mt-6 rounded-lg bg-red-50 px-4 py-3 text-sm text-red-700"
      >
        {{ error }}
      </p>
    </section>
  </PublicLayout>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import EmptyState from "@/components/ui/EmptyState.vue";
import PageHeader from "@/components/ui/PageHeader.vue";
import SpecialtyBadge from "@/components/ui/SpecialtyBadge.vue";
import PublicLayout from "@/layouts/PublicLayout.vue";
import { catalogApi } from "@/api/catalog";
import { apiErrorMessage } from "@/utils/apiErrorMessage";

const specialties = ref([]);
const keyword = ref("");
const loading = ref(false);
const error = ref("");

const filteredSpecialties = computed(() => {
  const q = keyword.value.trim().toLowerCase();
  if (!q) return specialties.value;
  return specialties.value.filter(
    (item) =>
      item.name?.toLowerCase().includes(q) ||
      item.description?.toLowerCase().includes(q),
  );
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
