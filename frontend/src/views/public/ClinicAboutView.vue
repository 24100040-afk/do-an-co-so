<template>
  <PublicLayout>
    <!-- Hero Banner sáng chuyển sắc giống Hồng Ngọc & các trang public khác -->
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
            {{ clinic?.name || "Phòng khám MedBook" }}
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
            <span class="font-medium text-[#0f5c54]">Giới thiệu</span>
          </nav>
          <p class="mt-4 max-w-lg text-sm leading-6 text-slate-600">
            Thông tin phòng khám, giờ làm việc, quy trình đi khám và cảm nhận
            thực tế từ người bệnh.
          </p>
        </div>

        <!-- Ảnh minh họa bên phải Hero Banner -->
        <div class="hidden justify-end md:flex">
          <div
            class="relative h-48 w-full max-w-lg overflow-hidden rounded-2xl shadow-lg"
          >
            <img
              src="https://images.unsplash.com/photo-1519494026892-80bbd2d6fd0d?auto=format&fit=crop&w=1000&q=80"
              alt="Giới thiệu phòng khám MedBook"
              class="h-full w-full object-cover object-center"
            />
            <div
              class="absolute inset-0 bg-gradient-to-r from-[#f2f8f7]/40 via-transparent to-transparent"
            ></div>
          </div>
        </div>
      </div>
    </section>

    <section class="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <p
        v-if="error"
        class="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
        role="alert"
      >
        {{ error }}
      </p>
      <Skeleton v-else-if="loading && !clinic" class="h-40" />

      <template v-else-if="clinic">
        <!-- Giới thiệu chung -->
        <div
          class="rounded-xl border border-slate-200/90 bg-white p-6 shadow-sm sm:p-8"
        >
          <h2 class="text-xl font-bold text-slate-900">
            Tổng quan về {{ clinic.name }}
          </h2>
          <p
            class="mt-3 max-w-4xl text-sm leading-7 text-slate-600 sm:text-base"
          >
            {{ clinic.introduction }}
          </p>
        </div>

        <!-- Số liệu nổi bật -->
        <ul
          class="mt-8 grid gap-5 sm:grid-cols-2 lg:grid-cols-4"
          aria-label="Số liệu phòng khám"
        >
          <li
            v-for="stat in stats"
            :key="stat.label"
            class="flex flex-col rounded-xl border border-slate-200/90 bg-white p-5 shadow-sm transition hover:-translate-y-0.5 hover:border-[#0f5c54]/40 hover:shadow-md"
          >
            <p class="text-sm font-medium text-slate-500">{{ stat.label }}</p>
            <p class="mt-2 text-3xl font-extrabold text-[#0f5c54]">
              {{ stat.value }}
            </p>
            <RouterLink
              v-if="stat.to"
              class="mt-3 inline-flex items-center gap-1 text-xs font-semibold text-[#0f5c54] transition hover:underline"
              :to="stat.to"
            >
              {{ stat.link }}
              <i
                class="fa-solid fa-arrow-right text-[10px]"
                aria-hidden="true"
              ></i>
            </RouterLink>
          </li>
        </ul>

        <!-- Liên hệ & Giờ làm việc -->
        <div class="mt-8 grid gap-6 lg:grid-cols-2">
          <section
            class="rounded-xl border border-slate-200/90 bg-white p-6 shadow-sm"
            aria-labelledby="clinic-contact"
          >
            <h2
              id="clinic-contact"
              class="flex items-center gap-2 text-lg font-bold text-slate-900"
            >
              <i
                class="fa-solid fa-location-dot text-[#0f5c54]"
                aria-hidden="true"
              ></i>
              Thông tin liên hệ
            </h2>
            <dl class="mt-4 space-y-3 text-sm">
              <div class="flex gap-3 border-b border-slate-100 pb-3">
                <dt class="w-24 shrink-0 font-semibold text-slate-800">
                  Địa chỉ
                </dt>
                <dd class="text-slate-600">{{ clinic.address }}</dd>
              </div>
              <div class="flex gap-3 border-b border-slate-100 pb-3">
                <dt class="w-24 shrink-0 font-semibold text-slate-800">
                  Điện thoại
                </dt>
                <dd class="font-medium text-[#0f5c54]">{{ clinic.phone }}</dd>
              </div>
              <div class="flex gap-3">
                <dt class="w-24 shrink-0 font-semibold text-slate-800">
                  Email
                </dt>
                <dd class="text-slate-600">{{ clinic.email }}</dd>
              </div>
            </dl>
            <p
              class="mt-5 rounded-lg border border-amber-200 bg-amber-50 px-3.5 py-2.5 text-xs text-amber-900"
            >
              Dữ liệu mô phỏng phục vụ mục đích học tập, không phải phòng khám
              thật.
            </p>
          </section>

          <section
            class="flex flex-col justify-between rounded-xl border border-slate-200/90 bg-white p-6 shadow-sm"
            aria-labelledby="clinic-hours"
          >
            <div>
              <h2
                id="clinic-hours"
                class="flex items-center gap-2 text-lg font-bold text-slate-900"
              >
                <i
                  class="fa-regular fa-clock text-[#0f5c54]"
                  aria-hidden="true"
                ></i>
                Giờ làm việc
              </h2>
              <ul class="mt-4 space-y-2.5 text-sm text-slate-600">
                <li
                  v-for="line in clinic.workingHours"
                  :key="line"
                  class="flex items-center gap-2.5 rounded-lg bg-slate-50 px-3.5 py-2.5"
                >
                  <i
                    class="fa-solid fa-circle-check text-xs text-[#0f5c54]"
                    aria-hidden="true"
                  ></i>
                  <span>{{ line }}</span>
                </li>
              </ul>
            </div>

            <RouterLink
              class="mt-6 inline-flex w-fit items-center gap-2 rounded-full bg-[#0f5c54] px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-[#0b4741]"
              to="/doctors"
            >
              <i class="fa-solid fa-user-doctor" aria-hidden="true"></i>
              Chọn bác sĩ và đặt lịch
            </RouterLink>
          </section>
        </div>

        <!-- Quy trình đi khám -->
        <section class="mt-10" aria-labelledby="clinic-process">
          <h2 id="clinic-process" class="text-xl font-bold text-slate-900">
            Quy trình đi khám tại MedBook
          </h2>
          <ol class="mt-4 grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
            <li
              v-for="(step, index) in processSteps"
              :key="step.title"
              class="rounded-xl border border-slate-200/90 bg-white p-5 shadow-sm transition hover:border-[#0f5c54]/40 hover:shadow-md"
            >
              <span
                class="inline-flex h-10 w-10 items-center justify-center rounded-full bg-[#0f5c54] text-sm font-bold text-white shadow-sm"
                aria-hidden="true"
              >
                {{ index + 1 }}
              </span>
              <h3 class="mt-4 text-base font-bold text-slate-900">
                {{ step.title }}
              </h3>
              <p class="mt-2 text-sm leading-6 text-slate-600">
                {{ step.text }}
              </p>
            </li>
          </ol>
        </section>

        <!-- Câu hỏi thường gặp -->
        <section class="mt-10" aria-labelledby="clinic-faq">
          <h2 id="clinic-faq" class="text-xl font-bold text-slate-900">
            Câu hỏi thường gặp
          </h2>
          <div
            class="mt-4 divide-y divide-slate-200 overflow-hidden rounded-xl border border-slate-200/90 bg-white shadow-sm"
          >
            <details
              v-for="item in faqs"
              :key="item.q"
              class="group px-5 py-4 transition open:bg-emerald-50/40"
            >
              <summary
                class="flex cursor-pointer list-none items-center justify-between gap-3 text-sm font-semibold text-slate-900 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[#0f5c54]"
              >
                <span>{{ item.q }}</span>
                <i
                  class="fa-solid fa-chevron-down text-xs text-[#0f5c54] transition group-open:rotate-180"
                  aria-hidden="true"
                ></i>
              </summary>
              <p class="mt-2.5 text-sm leading-6 text-slate-600">
                {{ item.a }}
              </p>
            </details>
          </div>
        </section>

        <!-- Đánh giá của người bệnh -->
        <section class="mt-10" aria-labelledby="clinic-reviews">
          <div class="mb-4 flex flex-wrap items-center justify-between gap-2">
            <h2 id="clinic-reviews" class="text-xl font-bold text-slate-900">
              Người bệnh nói gì về MedBook
            </h2>
            <RouterLink
              class="inline-flex items-center gap-1.5 text-sm font-semibold text-[#0f5c54] transition hover:underline"
              to="/reviews"
            >
              Xem tất cả đánh giá
              <i class="fa-solid fa-arrow-right text-xs" aria-hidden="true"></i>
            </RouterLink>
          </div>
          <div
            class="rounded-xl border border-slate-200/90 bg-white p-5 shadow-sm"
          >
            <ReviewList
              :reviews="reviews"
              show-doctor
              empty-text="Chưa có đánh giá nào"
            />
          </div>
        </section>
      </template>
    </section>
  </PublicLayout>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { Skeleton } from "@/components/ui";
import ReviewList from "@/components/reviews/ReviewList.vue";
import PublicLayout from "@/layouts/PublicLayout.vue";
import { clinicApi } from "@/api/clinic";
import { reviewsApi } from "@/api/reviews";
import { apiErrorMessage } from "@/utils/apiErrorMessage";

const clinic = ref(null);
const reviews = ref([]);
const loading = ref(false);
const error = ref("");

const processSteps = [
  {
    title: "Chọn bác sĩ và khung giờ",
    text: "Xem hồ sơ, đánh giá và lịch khám của bác sĩ, bấm vào một khung giờ còn trống.",
  },
  {
    title: "Xác nhận đặt lịch",
    text: "Chọn dịch vụ, khung giờ được giữ cho bạn 10 phút để xem lại và xác nhận.",
  },
  {
    title: "Đến khám đúng giờ",
    text: "Có mặt trước giờ hẹn, lễ tân tiếp đón và bác sĩ khám, kê đơn nếu cần.",
  },
  {
    title: "Thanh toán và xem kết quả",
    text: "Thanh toán tại quầy, xem kết quả khám, đơn thuốc, hóa đơn và đánh giá lần khám.",
  },
];

const faqs = [
  {
    q: "Đặt lịch có mất phí không?",
    a: "Không. Phí khám theo bảng giá dịch vụ và được thanh toán tại quầy sau khi khám.",
  },
  {
    q: "Tôi có thể đổi hoặc hủy lịch không?",
    a: "Có, trong mục Lịch hẹn, khi còn ít nhất 2 giờ trước giờ khám.",
  },
  {
    q: "Vì sao phải đăng nhập mới đặt được lịch?",
    a: "Lịch hẹn gắn với hồ sơ và bệnh án của chính bạn, để chỉ bạn và bác sĩ phụ trách xem được kết quả khám.",
  },
  {
    q: "Ai được viết đánh giá?",
    a: "Chỉ bệnh nhân đã hoàn thành lần khám, mỗi lần khám một đánh giá. Tên người đánh giá được rút gọn.",
  },
];

const stats = computed(() => [
  {
    label: "Bác sĩ đang nhận khám",
    value: clinic.value.doctorCount,
    to: "/doctors",
    link: "Xem bác sĩ",
  },
  {
    label: "Chuyên khoa",
    value: clinic.value.specialtyCount,
    to: "/specialties",
    link: "Xem chuyên khoa",
  },
  {
    label: "Dịch vụ khám",
    value: clinic.value.serviceCount,
    to: "/services",
    link: "Xem bảng giá",
  },
  {
    label: "Điểm đánh giá trung bình",
    value: clinic.value.averageRating
      ? `${clinic.value.averageRating.toFixed(1)}/5`
      : "Chưa có",
    to: "/reviews",
    link: `${clinic.value.reviewCount} đánh giá`,
  },
]);

onMounted(async () => {
  loading.value = true;
  try {
    const [info, latest] = await Promise.all([
      clinicApi.get(),
      reviewsApi.listPublic({ size: 3, sort: "rating,desc" }),
    ]);
    clinic.value = info;
    reviews.value = latest?.content ?? [];
  } catch (err) {
    error.value = apiErrorMessage(err);
  } finally {
    loading.value = false;
  }
});
</script>
