#!/usr/bin/env bash
set -euo pipefail

portal=https://central.sonatype.com/api/v1/publisher

central() {
  curl --fail-with-body --silent --show-error --max-time 120 \
    --header "Authorization: Bearer ${PP_AUTH_TOKEN:?Missing Central Portal token}" "$@"
}

case "${1:-}" in
  upload)
    archive="$2"
    deployment=$(central --request POST --form "bundle=@$archive" \
      "$portal/upload?publishingType=AUTOMATIC")
    [[ "$deployment" =~ ^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$ ]] || {
      echo 'Central Portal did not return a deployment ID' >&2
      exit 1
    }
    echo "$deployment"
    ;;
  wait)
    deployment="$2"
    [[ "$deployment" =~ ^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$ ]]
    coordinate="pkg:maven/io.github.salute-developers/sdds-uikit-compose@$3"
    for ((attempt=1; attempt<=90; attempt++)); do
      result=$(central --request POST "$portal/status?id=$deployment")
      state=$(jq -er --arg id "$deployment" 'select(.deploymentId == $id).deploymentState' <<< "$result")
      case "$state" in
        PUBLISHED)
          jq -e --arg coordinate "$coordinate" '.purls | index($coordinate) != null' <<< "$result" >/dev/null
          exit 0
          ;;
        PENDING|VALIDATING|VALIDATED|PUBLISHING) sleep 20 ;;
        *) echo "Central Portal deployment $deployment returned $state" >&2; exit 1 ;;
      esac
    done
    echo "Central Portal deployment $deployment did not reach PUBLISHED in time" >&2
    exit 1
    ;;
  *) echo 'Usage: compose-central-release.sh upload <zip> | wait <deployment> <version>' >&2; exit 2 ;;
esac
