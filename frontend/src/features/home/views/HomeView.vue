<script setup lang="ts">
</script>

<template>
  <div class="p-5 mb-4 bg-light rounded-3 shadow-sm">
    <div class="container-fluid py-5">
      <h1 class="display-5 fw-bold text-primary">{{ $t('home.title') }}</h1>
      <p class="col-md-10 fs-4">{{ $t('home.description') }}</p>
      <hr class="my-4">

      <div class="row mt-5">
        <div class="col-md-6 mb-4">
          <div class="card h-100 shadow-sm border-0">
            <div class="card-body">
              <h2 class="h4 mb-3"><i class="bi bi-person text-secondary"></i> {{ $t('home.anonymousHeader') }}</h2>
              <ul>
                <li>{{ $t('home.anonymousFeature1') }}</li>
                <li>{{ $t('home.anonymousFeature2') }}</li>
              </ul>
              <p class="text-muted small">{{ $t('home.anonymousNote') }}</p>
            </div>
          </div>
        </div>

        <div class="col-md-6 mb-4">
          <div class="card h-100 shadow-sm border-0">
            <div class="card-body">
              <h2 class="h4 mb-3"><i class="bi bi-person-check-fill text-primary"></i> {{ $t('home.authenticatedHeader') }}</h2>
              <ul>
                <li>{{ $t('home.authenticatedFeature1') }}</li>
                <li>{{ $t('home.authenticatedFeature2') }}</li>
                <li>{{ $t('home.authenticatedFeature3') }}</li>
              </ul>
              <p class="text-muted small">{{ $t('home.authenticatedNote') }}</p>
            </div>
          </div>
        </div>
      </div>

    </div>
  </div>


</template>



