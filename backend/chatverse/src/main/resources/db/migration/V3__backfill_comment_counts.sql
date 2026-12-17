update post p
set comments_count = counts.total
from (
    select parent.id, count(c.id) as total
    from post parent left join comment c on c.post_id = parent.id
    group by parent.id
) counts
where p.id = counts.id and p.comments_count <> counts.total;
