"use client";

import { useState, type FormEvent } from "react";
import { fieldErrors, staffApplicationSchema } from "@/lib/schemas";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";

/**
 * Demo form: validates with Zod and "submits" locally. A production build
 * would POST to a /api/staff-applications endpoint with the same
 * server-side validation posture as the rest of the API.
 */
export default function StaffApplicationPage() {
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [submitted, setSubmitted] = useState(false);

  function onSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setErrors({});
    const data = Object.fromEntries(new FormData(e.currentTarget));
    const parsed = staffApplicationSchema.safeParse(data);
    if (!parsed.success) {
      setErrors(fieldErrors(parsed.error));
      return;
    }
    setSubmitted(true);
  }

  return (
    <div className="mx-auto max-w-2xl px-4 py-12">
      <Card>
        <CardHeader>
          <CardTitle>Staff application</CardTitle>
          <CardDescription>
            We recruit moderators from the community every season. Demo form — submissions are not
            stored.
          </CardDescription>
        </CardHeader>
        <CardContent>
          {submitted ? (
            <Alert variant="success">
              Application received (demo). In production this would be reviewed by the staff team
              within a week.
            </Alert>
          ) : (
            <form onSubmit={onSubmit} className="space-y-4" noValidate aria-label="Staff application form">
              <div className="space-y-1.5">
                <Label htmlFor="characterName">Main character name</Label>
                <Input id="characterName" name="characterName" aria-invalid={!!errors.characterName} />
                {errors.characterName && <p className="type-small text-danger">{errors.characterName}</p>}
              </div>
              <div className="space-y-1.5">
                <Label htmlFor="age">Age</Label>
                <Input id="age" name="age" type="number" min={16} max={99} aria-invalid={!!errors.age} />
                {errors.age && <p className="type-small text-danger">{errors.age}</p>}
              </div>
              <div className="space-y-1.5">
                <Label htmlFor="experience">Previous moderation experience</Label>
                <Textarea id="experience" name="experience" aria-invalid={!!errors.experience} />
                {errors.experience && <p className="type-small text-danger">{errors.experience}</p>}
              </div>
              <div className="space-y-1.5">
                <Label htmlFor="motivation">Why do you want to join the team?</Label>
                <Textarea id="motivation" name="motivation" aria-invalid={!!errors.motivation} />
                {errors.motivation && <p className="type-small text-danger">{errors.motivation}</p>}
              </div>
              <Button type="submit">Submit application</Button>
            </form>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
