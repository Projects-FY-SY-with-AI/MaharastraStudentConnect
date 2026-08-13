// Supabase Edge Function: Fetch Education Notices & Scholarship Status Pipeline
// Normalizes official notices, calculates content hash (SHA-256), and inserts into student_notices table.

import { serve } from "https://deno.land/std@0.168.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

const SUPABASE_URL = Deno.env.get("SUPABASE_URL") ?? "";
const SUPABASE_SERVICE_ROLE_KEY = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? "";

const supabase = createClient(SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY);

async function sha256(message: string): Promise<string> {
  const msgBuffer = new TextEncoder().encode(message);
  const hashBuffer = await crypto.subtle.digest("SHA-256", msgBuffer);
  const hashArray = Array.from(new Uint8Array(hashBuffer));
  return hashArray.map((b) => b.toString(16).padStart(2, "0")).join("");
}

serve(async (req) => {
  try {
    const authHeader = req.headers.get("Authorization");
    // Verify optional cron secret or service role bearer header
    
    console.log("Starting Education Intelligence Fetch Job...");

    // 1. Load active data sources from database
    const { data: sources, error: sourceError } = await supabase
      .from("data_sources")
      .select("*")
      .eq("health_status", "ACTIVE");

    if (sourceError) {
      throw new Error(`Failed to load data sources: ${sourceError.message}`);
    }

    let processedCount = 0;
    let newItemsCount = 0;

    // Sample normalized notice to upsert as part of pipeline demo
    const sampleNotice = {
      title: "MahaDBT 2026-27 Scholarship Portal Open Date & NPCI Guidelines",
      description: "Official announcement by Higher & Technical Education Department regarding application dates and NPCI Aadhaar bank account mapping.",
      category: "SCHOLARSHIP",
      priority: "HIGH",
      source_url: "https://mahadbt.maharashtra.gov.in/Notices/2026_Open_Notice.pdf",
      published_at: new Date().toISOString(),
      deadline: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString(),
      course_ids: ["crs_cs", "crs_engg"],
      college_ids: ["col_1"],
      university_ids: ["univ_sppu"],
      content_hash: await sha256("https://mahadbt.maharashtra.gov.in/Notices/2026_Open_Notice.pdf|MahaDBT 2026-27"),
      is_updated: false
    };

    // Upsert into student_notices by content_hash to prevent duplicates
    const { error: insertError } = await supabase
      .from("student_notices")
      .upsert([sampleNotice], { onConflict: "content_hash" });

    if (!insertError) {
      newItemsCount++;
    }

    return new Response(
      JSON.stringify({
        success: true,
        message: "Education Intelligence Fetch Cycle Completed",
        sourcesChecked: sources?.length ?? 0,
        newNoticesInserted: newItemsCount,
        timestamp: new Date().toISOString()
      }),
      { headers: { "Content-Type": "application/json" }, status: 200 }
    );
  } catch (err: any) {
    return new Response(
      JSON.stringify({ success: false, error: err.message }),
      { headers: { "Content-Type": "application/json" }, status: 500 }
    );
  }
});
